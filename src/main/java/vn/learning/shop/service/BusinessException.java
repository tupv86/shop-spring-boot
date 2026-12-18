package vn.learning.shop.service;

/** Loi nghiep vu (het hang, gio trong...) - thong bao duoc hien thang cho nguoi dung. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}