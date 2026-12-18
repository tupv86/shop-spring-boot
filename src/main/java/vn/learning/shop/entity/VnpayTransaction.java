package vn.learning.shop.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Mot lan gui khach sang VNPAY thanh toan. Mot don co the co nhieu lan (thanh toan lai sau khi loi),
 * moi lan mot vnp_TxnRef rieng (VNPAY yeu cau TxnRef khong trung trong ngay).
 */
@Entity
@Table(name = "vnpay_transactions", indexes = @Index(name = "ux_vnpay_txn_ref", columnList = "txnRef", unique = true))
public class VnpayTransaction {

    public enum Status { PENDING, SUCCESS, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private ShopOrder order;

    /** vnp_TxnRef: ma giao dich phia merchant, gui sang va nhan lai tu VNPAY. */
    @Column(nullable = false, length = 100)
    private String txnRef;

    /** So tien VND (chua nhan 100). */
    @Column(nullable = false)
    private long amount;

    /** vnp_CreateDate yyyyMMddHHmmss - can cho API querydr/refund ve sau (vnp_TransactionDate). */
    @Column(nullable = false, length = 14)
    private String vnpCreateDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Status status = Status.PENDING;

    // ----- Thong tin VNPAY tra ve -----
    @Column(length = 2)
    private String responseCode;
    @Column(length = 2)
    private String transactionStatus;
    @Column(length = 15)
    private String transactionNo;
    @Column(length = 20)
    private String bankCode;
    @Column(length = 255)
    private String bankTranNo;
    @Column(length = 20)
    private String cardType;
    @Column(length = 14)
    private String payDate;

    /** Khoa lac quan: IPN va Return URL den cung luc thi chi 1 ben cap nhat duoc. */
    @Version
    private long version;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    protected VnpayTransaction() {
    }

    public VnpayTransaction(ShopOrder order, String txnRef, long amount, String vnpCreateDate) {
        this.order = order;
        this.txnRef = txnRef;
        this.amount = amount;
        this.vnpCreateDate = vnpCreateDate;
    }

    public Long getId() { return id; }
    public ShopOrder getOrder() { return order; }
    public String getTxnRef() { return txnRef; }
    public long getAmount() { return amount; }
    public String getVnpCreateDate() { return vnpCreateDate; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getResponseCode() { return responseCode; }
    public void setResponseCode(String responseCode) { this.responseCode = responseCode; }
    public String getTransactionStatus() { return transactionStatus; }
    public void setTransactionStatus(String transactionStatus) { this.transactionStatus = transactionStatus; }
    public String getTransactionNo() { return transactionNo; }
    public void setTransactionNo(String transactionNo) { this.transactionNo = transactionNo; }
    public String getBankCode() { return bankCode; }
    public void setBankCode(String bankCode) { this.bankCode = bankCode; }
    public String getBankTranNo() { return bankTranNo; }
    public void setBankTranNo(String bankTranNo) { this.bankTranNo = bankTranNo; }
    public String getCardType() { return cardType; }
    public void setCardType(String cardType) { this.cardType = cardType; }
    public String getPayDate() { return payDate; }
    public void setPayDate(String payDate) { this.payDate = payDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}