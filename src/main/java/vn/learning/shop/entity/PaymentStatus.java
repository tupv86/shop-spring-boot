package vn.learning.shop.entity;

public enum PaymentStatus {
    UNPAID("Chưa thanh toán"),
    PENDING("Chờ thanh toán"),
    PAID("Đã thanh toán"),
    FAILED("Thanh toán lỗi");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}