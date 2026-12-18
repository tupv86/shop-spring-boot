package vn.learning.shop.web;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import vn.learning.shop.entity.Product;
import vn.learning.shop.repository.ProductRepository;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/** Trang chu, danh sach va chi tiet san pham. */
@Controller
public class ShopController {

    private static final int PAGE_SIZE = 8;

    private final ProductRepository productRepository;

    public ShopController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("newProducts", productRepository.findTop8ByActiveTrueOrderByCreatedAtDesc());
        return "shop/home";
    }

    @GetMapping("/products")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long category,
                       @RequestParam(defaultValue = "new") String sort,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Sort s = switch (sort) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "name" -> Sort.by("name").ascending();
            default -> Sort.by("createdAt").descending();
        };
        String keyword = q == null ? "" : q.trim(); // khong truyen null: PostgreSQL khong suy duoc kieu
        Page<Product> result = productRepository.search(keyword, category, true,
                PageRequest.of(Math.max(page, 0), PAGE_SIZE, s));
        model.addAttribute("page", result);
        model.addAttribute("q", keyword);
        model.addAttribute("category", category);
        model.addAttribute("sort", sort);
        return "shop/products";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Product p = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Không tìm thấy sản phẩm"));
        model.addAttribute("product", p);
        if (p.getCategory() != null) {
            model.addAttribute("related",
                    productRepository.findTop4ByActiveTrueAndCategoryIdAndIdNot(p.getCategory().getId(), p.getId()));
        }
        return "shop/product-detail";
    }
}