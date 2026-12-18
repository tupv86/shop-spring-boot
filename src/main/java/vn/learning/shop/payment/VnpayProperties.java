package vn.learning.shop.payment;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cau hinh VNPAY (prefix "vnpay" trong application.properties).
 * tmnCode va hashSecret la THONG TIN BI MAT: dat qua bien moi truong VNPAY_TMN_CODE, VNPAY_HASH_SECRET,
 * khong ghi vao file va khong commit len git.
 */
@ConfigurationProperties(prefix = "vnpay")
public record VnpayProperties(
        String tmnCode,
        String hashSecret,
        String payUrl,
        String returnUrl,
        String version,
        String locale,
        String orderType,
        int expireMinutes) {

    /** Gia tri mac dinh theo tai lieu dac ta, dung khi khong khai bao trong properties. */
    public VnpayProperties {
        payUrl = blank(payUrl) ? "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html" : payUrl;
        returnUrl = blank(returnUrl) ? "http://localhost:8085/payment/vnpay/return" : returnUrl;
        version = blank(version) ? "2.1.1" : version;
        locale = blank(locale) ? "vn" : locale;
        orderType = blank(orderType) ? "other" : orderType;
        expireMinutes = expireMinutes <= 0 ? 15 : expireMinutes;
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    public boolean isConfigured() {
        return tmnCode != null && !tmnCode.isBlank() && hashSecret != null && !hashSecret.isBlank();
    }
}