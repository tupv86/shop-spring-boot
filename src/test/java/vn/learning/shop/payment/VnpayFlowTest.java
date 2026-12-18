package vn.learning.shop.payment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.util.UriComponentsBuilder;
import vn.learning.shop.dto.CheckoutForm;
import vn.learning.shop.entity.*;
import vn.learning.shop.repository.OrderRepository;
import vn.learning.shop.repository.ProductRepository;
import vn.learning.shop.repository.VnpayTransactionRepository;
import vn.learning.shop.service.CartLine;
import vn.learning.shop.service.OrderService;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Gia lap toan bo luong: dat don -> tao URL VNPAY -> VNPAY goi IPN / Return URL. */
@SpringBootTest
class VnpayFlowTest {

    @Autowired WebApplicationContext context;
    @Autowired VnpayService vnpayService;
    @Autowired VnpayProperties props;
    @Autowired OrderService orderService;
    @Autowired OrderRepository orderRepository;
    @Autowired ProductRepository productRepository;
    @Autowired VnpayTransactionRepository txnRepository;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private ShopOrder placeVnpayOrder() {
        Product product = productRepository.findAll().stream().filter(p -> p.getStock() > 2).findFirst().orElseThrow();
        CheckoutForm form = new CheckoutForm();
        form.setReceiverName("Nguyen Van Test");
        form.setPhone("0912345678");
        form.setAddress("1 Duong Test, Ha Noi");
        form.setPaymentMethod(PaymentMethod.VNPAY);
        return orderService.placeOrder("khach", form, List.of(new CartLine(product, 1)));
    }

    /** Lay tham so tu URL thanh toan (giong VNPAY doc request cua merchant). */
    private static Map<String, String> paramsOf(String url) {
        Map<String, String> m = new HashMap<>();
        UriComponentsBuilder.fromUriString(url).build().getQueryParams()
                .forEach((k, v) -> m.put(k, URLDecoder.decode(v.get(0), StandardCharsets.UTF_8)));
        return m;
    }

    /** Dung du lieu VNPAY se gui ve va ky bang Hash Secret (dong vai VNPAY). */
    private Map<String, String> vnpayCallback(Map<String, String> req, String amount, String responseCode) {
        Map<String, String> m = new HashMap<>();
        m.put("vnp_TmnCode", req.get("vnp_TmnCode"));
        m.put("vnp_TxnRef", req.get("vnp_TxnRef"));
        m.put("vnp_Amount", amount);
        m.put("vnp_OrderInfo", req.get("vnp_OrderInfo"));
        m.put("vnp_ResponseCode", responseCode);
        m.put("vnp_TransactionStatus", responseCode.equals("00") ? "00" : "02");
        m.put("vnp_TransactionNo", "14123456");
        m.put("vnp_BankCode", "NCB");
        m.put("vnp_CardType", "ATM");
        m.put("vnp_PayDate", "20261218103000");
        m.put("vnp_SecureHash", VnpaySigner.sign(m, props.hashSecret()));
        return m;
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder withParams(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b, Map<String, String> p) {
        p.forEach(b::param);
        return b;
    }

    @Test
    void paymentUrlFollowsSpec() {
        ShopOrder order = placeVnpayOrder();
        String url = vnpayService.createPaymentUrl(order.getId(), "khach", "127.0.0.1", "VNBANK");
        assertTrue(url.startsWith(props.payUrl() + "?"));
        Map<String, String> p = paramsOf(url);
        assertEquals("2.1.1", p.get("vnp_Version"));
        assertEquals("pay", p.get("vnp_Command"));
        assertEquals(String.valueOf(order.getTotalAmount() * 100), p.get("vnp_Amount"));
        assertEquals("VND", p.get("vnp_CurrCode"));
        assertEquals("VNBANK", p.get("vnp_BankCode"));
        assertTrue(p.get("vnp_CreateDate").matches("\\d{14}"));
        assertTrue(p.get("vnp_ExpireDate").compareTo(p.get("vnp_CreateDate")) > 0);
        assertTrue(p.get("vnp_TxnRef").matches("[0-9A-Za-z]+"));
        assertTrue(VnpaySigner.verify(p, props.hashSecret()), "chu ky trong URL phai hop le");
        assertEquals(PaymentStatus.PENDING, orderRepository.findById(order.getId()).orElseThrow().getPaymentStatus());
    }

    @Test
    void ipnSuccessThenDuplicateThenReturnUrl() throws Exception {
        ShopOrder order = placeVnpayOrder();
        Map<String, String> req = paramsOf(vnpayService.createPaymentUrl(order.getId(), "khach", "127.0.0.1", null));
        Map<String, String> cb = vnpayCallback(req, req.get("vnp_Amount"), "00");

        mvc.perform(withParams(get("/payment/vnpay/ipn"), cb))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.RspCode").value("00"));
        assertEquals(PaymentStatus.PAID, orderRepository.findById(order.getId()).orElseThrow().getPaymentStatus());
        VnpayTransaction txn = txnRepository.findByTxnRef(req.get("vnp_TxnRef")).orElseThrow();
        assertEquals(VnpayTransaction.Status.SUCCESS, txn.getStatus());
        assertEquals("14123456", txn.getTransactionNo());

        // VNPAY goi lai IPN (retry) -> 02 da xu ly, khong cap nhat lai
        mvc.perform(withParams(get("/payment/vnpay/ipn"), cb))
                .andExpect(jsonPath("$.RspCode").value("02"));

        // Khach quay ve Return URL (khong can dang nhap) -> chuyen toi trang don hang
        mvc.perform(withParams(get("/payment/vnpay/return"), cb))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders/" + order.getId()))
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void ipnRejectsBadChecksumWrongAmountAndUnknownTxn() throws Exception {
        ShopOrder order = placeVnpayOrder();
        Map<String, String> req = paramsOf(vnpayService.createPaymentUrl(order.getId(), "khach", "127.0.0.1", null));

        Map<String, String> tampered = vnpayCallback(req, req.get("vnp_Amount"), "00");
        tampered.put("vnp_ResponseCode", "24");
        mvc.perform(withParams(get("/payment/vnpay/ipn"), tampered)).andExpect(jsonPath("$.RspCode").value("97"));

        Map<String, String> wrongAmount = vnpayCallback(req, "100", "00");
        mvc.perform(withParams(get("/payment/vnpay/ipn"), wrongAmount)).andExpect(jsonPath("$.RspCode").value("04"));

        Map<String, String> unknown = new HashMap<>(req);
        unknown.put("vnp_TxnRef", "KHONGTONTAI");
        mvc.perform(withParams(get("/payment/vnpay/ipn"), vnpayCallback(unknown, req.get("vnp_Amount"), "00")))
                .andExpect(jsonPath("$.RspCode").value("01"));

        assertEquals(PaymentStatus.PENDING, orderRepository.findById(order.getId()).orElseThrow().getPaymentStatus());
    }

    @Test
    void failedPaymentCanBeRetriedWithNewTxnRef() throws Exception {
        ShopOrder order = placeVnpayOrder();
        Map<String, String> first = paramsOf(vnpayService.createPaymentUrl(order.getId(), "khach", "127.0.0.1", null));
        mvc.perform(withParams(get("/payment/vnpay/ipn"), vnpayCallback(first, first.get("vnp_Amount"), "24")))
                .andExpect(jsonPath("$.RspCode").value("00"));
        ShopOrder afterFail = orderRepository.findById(order.getId()).orElseThrow();
        assertEquals(PaymentStatus.FAILED, afterFail.getPaymentStatus());
        assertTrue(afterFail.isAwaitingOnlinePayment(), "khach duoc thanh toan lai");

        Map<String, String> second = paramsOf(vnpayService.createPaymentUrl(order.getId(), "khach", "127.0.0.1", null));
        assertNotEquals(first.get("vnp_TxnRef"), second.get("vnp_TxnRef"));
        mvc.perform(withParams(get("/payment/vnpay/ipn"), vnpayCallback(second, second.get("vnp_Amount"), "00")))
                .andExpect(jsonPath("$.RspCode").value("00"));
        assertEquals(PaymentStatus.PAID, orderRepository.findById(order.getId()).orElseThrow().getPaymentStatus());
    }

    @Test
    void otherUserCannotCreatePaymentForSomeoneElsesOrder() {
        ShopOrder order = placeVnpayOrder();
        assertThrows(vn.learning.shop.service.BusinessException.class,
                () -> vnpayService.createPaymentUrl(order.getId(), "admin", "127.0.0.1", null));
    }
}