package vn.learning.shop.service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import vn.learning.shop.entity.Product;
import vn.learning.shop.repository.ProductRepository;

import java.io.Serializable;
import java.util.*;

/**
 * Gio hang luu trong HTTP session: moi trinh duyet co mot gio rieng.
 * Chi luu productId -> so luong; khi hien thi moi doc san pham tu DB.
 */
@Service
@SessionScope
public class CartService implements Serializable {

    public static final int MAX_QTY_PER_ITEM = 99;

    private final Map<Long, Integer> items = new LinkedHashMap<>();
    private final transient ProductRepository productRepository;

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /** Them san pham; tra ve thong bao loi neu khong hop le, null neu thanh cong. */
    public String add(Long productId, int quantity) {
        Product p = productRepository.findById(productId).orElse(null);
        if (p == null || !p.isActive()) {
            return "Sản phẩm không tồn tại";
        }
        int newQty = items.getOrDefault(productId, 0) + Math.max(1, quantity);
        if (newQty > p.getStock()) {
            return "Chỉ còn " + p.getStock() + " sản phẩm \"" + p.getName() + "\" trong kho";
        }
        items.put(productId, Math.min(newQty, MAX_QTY_PER_ITEM));
        return null;
    }

    public void update(Long productId, int quantity) {
        if (quantity <= 0) {
            items.remove(productId);
        } else if (items.containsKey(productId)) {
            items.put(productId, Math.min(quantity, MAX_QTY_PER_ITEM));
        }
    }

    public void remove(Long productId) {
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public int getTotalQuantity() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Doc san pham tu DB; tu bo san pham da bi xoa/an khoi gio. */
    public List<CartLine> getLines() {
        Map<Long, Product> products = new HashMap<>();
        productRepository.findAllById(items.keySet()).forEach(p -> products.put(p.getId(), p));
        List<CartLine> lines = new ArrayList<>();
        Iterator<Map.Entry<Long, Integer>> it = items.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Long, Integer> e = it.next();
            Product p = products.get(e.getKey());
            if (p == null || !p.isActive()) {
                it.remove();
            } else {
                lines.add(new CartLine(p, e.getValue()));
            }
        }
        return lines;
    }

    public static long total(List<CartLine> lines) {
        return lines.stream().mapToLong(CartLine::subtotal).sum();
    }
}