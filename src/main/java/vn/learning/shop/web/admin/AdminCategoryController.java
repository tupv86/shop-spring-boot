package vn.learning.shop.web.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.learning.shop.entity.Category;
import vn.learning.shop.repository.CategoryRepository;
import vn.learning.shop.repository.ProductRepository;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public AdminCategoryController(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public String list(Model model) {
        var cats = categoryRepository.findAllByOrderByNameAsc();
        Map<Long, Long> counts = new HashMap<>();
        cats.forEach(c -> counts.put(c.getId(), productRepository.countByCategoryId(c.getId())));
        model.addAttribute("categories", cats);
        model.addAttribute("counts", counts);
        return "admin/categories";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id, @RequestParam String name,
                       @RequestParam(required = false) String icon, RedirectAttributes ra) {
        name = name == null ? "" : name.trim();
        if (name.isEmpty() || name.length() > 100) {
            ra.addFlashAttribute("error", "Tên danh mục dài 1–100 ký tự");
            return "redirect:/admin/categories";
        }
        Category c = id == null ? new Category() : categoryRepository.findById(id).orElseThrow();
        if (!name.equalsIgnoreCase(c.getName()) && categoryRepository.existsByNameIgnoreCase(name)) {
            ra.addFlashAttribute("error", "Danh mục \"" + name + "\" đã tồn tại");
            return "redirect:/admin/categories";
        }
        c.setName(name);
        c.setIcon(icon == null || icon.isBlank() ? "📦" : icon.trim());
        categoryRepository.save(c);
        ra.addFlashAttribute("success", "Đã lưu danh mục \"" + name + "\"");
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        if (productRepository.countByCategoryId(id) > 0) {
            ra.addFlashAttribute("error", "Danh mục còn sản phẩm, hãy chuyển hoặc xóa sản phẩm trước");
        } else {
            categoryRepository.deleteById(id);
            ra.addFlashAttribute("success", "Đã xóa danh mục");
        }
        return "redirect:/admin/categories";
    }
}