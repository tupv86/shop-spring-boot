package vn.learning.shop.payment;

import java.util.Map;

/** Bang ma loi vnp_ResponseCode (muc 2.5.7.1 tai lieu dac ta) de hien thi cho khach. */
public final class VnpayResponseCodes {

    private static final Map<String, String> MESSAGES = Map.ofEntries(
            Map.entry("00", "Giao dịch thành công"),
            Map.entry("05", "Tài khoản không đủ số dư để thực hiện giao dịch"),
            Map.entry("06", "Nhập sai mật khẩu xác thực giao dịch (OTP)"),
            Map.entry("07", "Trừ tiền thành công nhưng giao dịch bị nghi ngờ, chờ xác nhận"),
            Map.entry("09", "Thẻ/Tài khoản chưa đăng ký dịch vụ InternetBanking"),
            Map.entry("10", "Xác thực thông tin thẻ/tài khoản không đúng quá 3 lần"),
            Map.entry("11", "Đã hết hạn chờ thanh toán"),
            Map.entry("12", "Thẻ/Tài khoản bị khóa"),
            Map.entry("24", "Bạn đã hủy giao dịch"),
            Map.entry("65", "Tài khoản đã vượt quá hạn mức giao dịch trong ngày"),
            Map.entry("75", "Ngân hàng thanh toán đang bảo trì"),
            Map.entry("79", "Nhập sai mật khẩu thanh toán quá số lần quy định"),
            Map.entry("99", "Lỗi khác"));

    private VnpayResponseCodes() {
    }

    public static String message(String code) {
        return MESSAGES.getOrDefault(code, "Giao dịch không thành công (mã " + code + ")");
    }
}