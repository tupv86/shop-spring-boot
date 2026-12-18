package vn.learning.shop.payment;

/**
 * Ket qua xu ly du lieu VNPAY gui ve.
 * rspCode/message: tra lai cho VNPAY o IPN (muc 2.5.7.1: 00, 01, 02, 04, 97, 99).
 * orderId/paid/customerMessage: dung cho trang Return URL hien thi cho khach.
 */
public record VnpayCallbackResult(String rspCode, String message, Long orderId, boolean paid, String customerMessage) {

    public static VnpayCallbackResult invalidChecksum() {
        return new VnpayCallbackResult("97", "Invalid Checksum", null, false, "Chữ ký không hợp lệ");
    }

    public static VnpayCallbackResult orderNotFound() {
        return new VnpayCallbackResult("01", "Order not Found", null, false, "Không tìm thấy giao dịch");
    }

    public static VnpayCallbackResult invalidAmount(Long orderId) {
        return new VnpayCallbackResult("04", "Invalid Amount", orderId, false, "Số tiền không khớp");
    }

    public static VnpayCallbackResult alreadyConfirmed(Long orderId, boolean paid) {
        return new VnpayCallbackResult("02", "Order already confirmed", orderId, paid,
                paid ? "Đơn hàng đã được thanh toán" : "Giao dịch đã được ghi nhận trước đó");
    }

    public static VnpayCallbackResult confirmed(Long orderId, boolean paid, String customerMessage) {
        return new VnpayCallbackResult("00", "Confirm Success", orderId, paid, customerMessage);
    }
}