package vn.learning.shop.entity;

import jakarta.persistence.*;

/**
 * Mot dong trong don hang. Luu lai ten va gia tai thoi diem mua,
 * de sau nay sua gia san pham thi don cu khong bi thay doi.
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private ShopOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, length = 200)
    private String productName;

    @Column(nullable = false)
    private long unitPrice;

    @Column(nullable = false)
    private int quantity;

    public OrderItem() {
    }

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.productName = product.getName();
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
    }

    public long getSubtotal() {
        return unitPrice * quantity;
    }

    public Long getId() { return id; }
    public ShopOrder getOrder() { return order; }
    void setOrder(ShopOrder order) { this.order = order; }
    public Product getProduct() { return product; }
    public String getProductName() { return productName; }
    public long getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
}
