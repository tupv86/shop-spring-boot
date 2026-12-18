package vn.learning.shop.payment;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.learning.shop.service.BusinessException;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/payment/vnpay")
public class VnpayController {

    private static final Logger log = LoggerFactory.getLogger(VnpayController.class);

    private final VnpayService vnpayService;

    public VnpayController(VnpayService vnpayService) {
        this.vnpayService = vnpayService;
    }

    /** Khach bam "Thanh toan qua VNPAY" (lan dau hoac thanh toan lai) tren trang don hang. */
    @PostMapping("/pay/{orderId}")
    public String pay(@PathVariable Long orderId, @RequestParam(required = false) String bankCode,
                      Principal principal, HttpServletRequest request, RedirectAttributes ra) {
        try {
            return "redirect:" + vnpayService.createPaymentUrl(orderId, principal.getName(), clientIp(request), bankCode);
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/orders/" + orderId;
        }
    }

    /**
     * Return URL: VNPAY chuyen trinh duyet cua khach ve day sau khi thanh toan.
     * Chi de HIEN THI ket qua; neu IPN chua toi (vd chay localhost, VNPAY khong goi vao duoc)
     * thi ket qua co chu ky hop le o day cung duoc ghi nhan - xu ly idempotent nen khong bi ghi 2 lan.
     */
    @GetMapping("/return")
    public String returnUrl(HttpServletRequest request, RedirectAttributes ra) {
        VnpayCallbackResult r = process(request);
        if (r.orderId() == null) {
            ra.addFlashAttribute("error", "Kết quả thanh toán không hợp lệ: " + r.customerMessage());
            return "redirect:/orders";
        }
        ra.addFlashAttribute(r.paid() ? "success" : "error",
                (r.paid() ? "Thanh toán VNPAY thành công cho đơn #" : "Thanh toán đơn #") + r.orderId()
                        + (r.paid() ? "" : " chưa thành công: " + r.customerMessage()));
        return "redirect:/orders/" + r.orderId();
    }

    /**
     * IPN URL: VNPAY goi truc tiep (server-to-server) de bao ket qua. Tra JSON {RspCode, Message}.
     * Dang ky URL nay tren trang quan tri merchant VNPAY (phai la dia chi public, vd https://shop.vn/payment/vnpay/ipn).
     */
    @GetMapping(value = "/ipn", produces = "application/json")
    @ResponseBody
    public Map<String, String> ipn(HttpServletRequest request) {
        VnpayCallbackResult r = process(request);
        return Map.of("RspCode", r.rspCode(), "Message", r.message());
    }

    private VnpayCallbackResult process(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((k, v) -> {
            if (v.length > 0) {
                params.put(k, v[0]);
            }
        });
        try {
            return vnpayService.handleCallback(params);
        } catch (ObjectOptimisticLockingFailureException e) {
            // IPN va Return URL cap nhat cung luc: ben den sau coi nhu "da xu ly"
            return vnpayService.handleCallback(params);
        } catch (RuntimeException e) {
            log.error("VNPAY: loi xu ly ket qua txnRef={}", params.get("vnp_TxnRef"), e);
            return new VnpayCallbackResult("99", "Unknown error", null, false, "Lỗi hệ thống");
        }
    }

    /** IP khach hang (vnp_IpAddr). Neu chay sau reverse proxy can cau hinh server.forward-headers-strategy. */
    static String clientIp(HttpServletRequest request) {
        return request.getRemoteAddr();
    }
}