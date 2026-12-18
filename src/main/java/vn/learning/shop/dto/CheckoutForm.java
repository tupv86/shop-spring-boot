package vn.learning.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import vn.learning.shop.entity.PaymentMethod;

public class CheckoutForm {

    @NotBlank(message = "Vui lòng nhập tên người nhận")
    @Size(max = 100)
    private String receiverName;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^0\\d{9,10}$", message = "Số điện thoại gồm 10–11 số, bắt đầu bằng 0")
    private String phone;

    @NotBlank(message = "Vui lòng nhập địa chỉ giao hàng")
    @Size(max = 300)
    private String address;

    @Size(max = 500)
    private String note;

    private PaymentMethod paymentMethod = PaymentMethod.COD;

    /** Tuy chon cho VNPAY: rong / VNPAYQR / VNBANK / INTCARD. */
    @Pattern(regexp = "^(|VNPAYQR|VNBANK|INTCARD)$", message = "Phương thức không hợp lệ")
    private String bankCode;

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getBankCode() { return bankCode; }
    public void setBankCode(String bankCode) { this.bankCode = bankCode; }
}