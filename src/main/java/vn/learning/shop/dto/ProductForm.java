package vn.learning.shop.dto;

import jakarta.validation.constraints.*;
import vn.learning.shop.entity.Product;

/** Form them/sua san pham trong trang quan tri. */
public class ProductForm {

    private Long id;

    @NotBlank(message = "Vui lòng nhập tên sản phẩm")
    @Size(max = 200)
    private String name;

    @Size(max = 2000)
    private String description;

    @NotNull(message = "Vui lòng nhập giá")
    @Min(value = 0, message = "Giá không được âm")
    private Long price;

    @NotNull(message = "Vui lòng nhập tồn kho")
    @Min(value = 0, message = "Tồn kho không được âm")
    private Integer stock;

    @NotNull(message = "Vui lòng chọn danh mục")
    private Long categoryId;

    private boolean active = true;

    private String imageUrl;

    public static ProductForm from(Product p) {
        ProductForm f = new ProductForm();
        f.id = p.getId();
        f.name = p.getName();
        f.description = p.getDescription();
        f.price = p.getPrice();
        f.stock = p.getStock();
        f.categoryId = p.getCategory() != null ? p.getCategory().getId() : null;
        f.active = p.isActive();
        f.imageUrl = p.getImageUrl();
        return f;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}