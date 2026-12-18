package vn.learning.shop.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import vn.learning.shop.entity.Category;
import vn.learning.shop.repository.CategoryRepository;
import vn.learning.shop.service.CartService;

import java.util.List;

/** Them du lieu dung chung cho moi trang (menu danh muc, so mon trong gio). */
@ControllerAdvice
public class GlobalModelAdvice {

    private final CartService cart;
    private final CategoryRepository categoryRepository;

    public GlobalModelAdvice(CartService cart, CategoryRepository categoryRepository) {
        this.cart = cart;
        this.categoryRepository = categoryRepository;
    }

    @ModelAttribute("cartCount")
    public int cartCount() {
        return cart.getTotalQuantity();
    }

    @ModelAttribute("allCategories")
    public List<Category> allCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }
}