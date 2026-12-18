package vn.learning.shop.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.learning.shop.entity.*;
import vn.learning.shop.repository.OrderRepository;
import vn.learning.shop.repository.VnpayTransactionRepository;
import vn.learning.shop.service.BusinessException;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Ket noi Cong thanh toan VNPAY (vnp_Command=pay) theo tai lieu dac ta 2.1.1.
 * Luong: tao URL thanh toan -> khach thanh toan tai VNPAY -> VNPAY goi IPN (server-to-server)
 * va chuyen khach ve Return URL. Ca 2 deu di qua handleCallback() va cho ket qua giong nhau.
 */
@Service
public class VnpayService {

    private static final Logger log = LoggerFactory.getLogger(VnpayService.class);
    /** Tai lieu yeu cau GMT+7. Luu y: "Etc/GMT+7" trong code demo cu thuc ra la UTC-7! */
    static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    static final DateTimeFormatter VNP_DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final VnpayProperties props;
    private final OrderRepository orderRepository;
    private final VnpayTransactionRepository txnRepository;

    public VnpayService(VnpayProperties props, OrderRepository orderRepository,
                        VnpayTransactionRepository txnRepository) {
        this.props = props;
        this.orderRepository = orderRepository;
        this.txnRepository = txnRepository;
    }

    public boolean isEnabled() {
        return props.isConfigured();
    }

    /**
     * Tao giao dich moi va tra ve URL de chuyen khach sang VNPAY.
     * @param bankCode rong = khach tu chon phuong thuc tai VNPAY; VNPAYQR / VNBANK / INTCARD = chon san.
     */
    @Transactional
    public String createPaymentUrl(Long orderId, String username, String clientIp, String bankCode) {
        if (!isEnabled()) {
            throw new BusinessException("Chưa cấu hình VNPAY (thiếu VNPAY_TMN_CODE / VNPAY_HASH_SECRET)");
        }
        ShopOrder order = orderRepository.findWithItemsById(orderId)
                .filter(o -> o.getUser().getUsername().equals(username))
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng"));
        if (!order.isAwaitingOnlinePayment()) {
            throw new BusinessException("Đơn hàng #" + orderId + " không ở trạng thái chờ thanh toán");
        }

        ZonedDateTime now = ZonedDateTime.now(VN_ZONE);
        String createDate = now.format(VNP_DATE);
        String expireDate = now.plusMinutes(props.expireMinutes()).format(VNP_DATE);
        // TxnRef chi gom chu + so, khong trung trong ngay: <maDon>T<HHmmss><2 so ngau nhien>
        String txnRef = order.getId() + "T" + now.format(DateTimeFormatter.ofPattern("HHmmss"))
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100));

        Map<String, String> p = new LinkedHashMap<>();
        p.put("vnp_Version", props.version());
        p.put("vnp_Command", "pay");
        p.put("vnp_TmnCode", props.tmnCode());
        p.put("vnp_Amount", String.valueOf(order.getTotalAmount() * 100)); // VND x 100 (muc 2.5.3.1)
        p.put("vnp_CurrCode", "VND");
        if (bankCode != null && !bankCode.isBlank()) {
            p.put("vnp_BankCode", bankCode.trim());
        }
        p.put("vnp_TxnRef", txnRef);
        p.put("vnp_OrderInfo", "Thanh toan don hang " + order.getId()); // tieng Viet khong dau
        p.put("vnp_OrderType", props.orderType());
        p.put("vnp_Locale", props.locale());
        p.put("vnp_ReturnUrl", props.returnUrl());
        p.put("vnp_IpAddr", clientIp);
        p.put("vnp_CreateDate", createDate);
        p.put("vnp_ExpireDate", expireDate);

        String query = VnpaySigner.canonicalQuery(p);
        String secureHash = VnpaySigner.hmacSha512(props.hashSecret(), query);

        txnRepository.save(new VnpayTransaction(order, txnRef, order.getTotalAmount(), createDate));
        order.setPaymentStatus(PaymentStatus.PENDING);
        log.info("VNPAY: tao giao dich txnRef={} cho don #{} so tien {}", txnRef, order.getId(), order.getTotalAmount());

        return props.payUrl() + "?" + query + "&" + VnpaySigner.SECURE_HASH + "=" + secureHash;
    }

    /**
     * Xu ly du lieu VNPAY gui ve (IPN hoac Return URL) theo dung thu tu kiem tra cua VNPAY:
     * chu ky -> ma giao dich -> so tien -> trang thai truoc do -> cap nhat.
     * Idempotent: goi lai lan 2 tra ve "02 - da xu ly" va khong thay doi gi.
     */
    @Transactional
    public VnpayCallbackResult handleCallback(Map<String, String> params) {
        if (!isEnabled() || !VnpaySigner.verify(params, props.hashSecret())) {
            log.warn("VNPAY: sai chu ky, txnRef={}", params.get("vnp_TxnRef"));
            return VnpayCallbackResult.invalidChecksum();
        }
        VnpayTransaction txn = txnRepository.findByTxnRef(params.getOrDefault("vnp_TxnRef", "")).orElse(null);
        if (txn == null) {
            return VnpayCallbackResult.orderNotFound();
        }
        ShopOrder order = txn.getOrder();
        if (!String.valueOf(txn.getAmount() * 100).equals(params.get("vnp_Amount"))) {
            log.warn("VNPAY: so tien khong khop txnRef={} vnp_Amount={}", txn.getTxnRef(), params.get("vnp_Amount"));
            return VnpayCallbackResult.invalidAmount(order.getId());
        }
        if (txn.getStatus() != VnpayTransaction.Status.PENDING) {
            return VnpayCallbackResult.alreadyConfirmed(order.getId(), order.isPaid());
        }

        String responseCode = params.get("vnp_ResponseCode");
        String transactionStatus = params.get("vnp_TransactionStatus");
        boolean success = "00".equals(responseCode) && "00".equals(transactionStatus);

        txn.setResponseCode(responseCode);
        txn.setTransactionStatus(transactionStatus);
        txn.setTransactionNo(params.get("vnp_TransactionNo"));
        txn.setBankCode(params.get("vnp_BankCode"));
        txn.setBankTranNo(params.get("vnp_BankTranNo"));
        txn.setCardType(params.get("vnp_CardType"));
        txn.setPayDate(params.get("vnp_PayDate"));
        txn.setStatus(success ? VnpayTransaction.Status.SUCCESS : VnpayTransaction.Status.FAILED);

        if (success) {
            order.setPaymentStatus(PaymentStatus.PAID);
            if (order.getStatus() == OrderStatus.CANCELLED) {
                // Khach huy don trong luc dang o trang VNPAY ma van tra tien thanh cong
                log.error("VNPAY: don #{} da huy nhung thanh toan thanh cong txnRef={} -> CAN HOAN TIEN",
                        order.getId(), txn.getTxnRef());
            }
            log.info("VNPAY: thanh toan thanh cong don #{} txnRef={} transactionNo={}",
                    order.getId(), txn.getTxnRef(), txn.getTransactionNo());
            return VnpayCallbackResult.confirmed(order.getId(), true, "Thanh toán thành công");
        }
        if (!order.isPaid()) {
            order.setPaymentStatus(PaymentStatus.FAILED);
        }
        log.info("VNPAY: thanh toan KHONG thanh cong don #{} txnRef={} responseCode={}",
                order.getId(), txn.getTxnRef(), responseCode);
        return VnpayCallbackResult.confirmed(order.getId(), false, VnpayResponseCodes.message(responseCode));
    }
}