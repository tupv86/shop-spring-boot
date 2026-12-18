package vn.learning.shop.web.admin;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.learning.shop.dto.ProductForm;
import vn.learning.shop.entity.Product;
import vn.learning.shop.repository.CategoryRepository;
import vn.learning.shop.repository.ProductRepository;
import vn.learning.shop.service.BusinessException;
import vn.learning.shop.service.FileStorageService;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final FileStorageService storage;

    public AdminProductController(ProductRepository productRepository, CategoryRepository categoryRepository,
                                  FileStorageService storage) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.storage = storage;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long category,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        String keyword = (q == null || q.isBlank()) ? null : q.trim();
        model.addAttribute("page", productRepository.search(keyword, category, false,
                PageRequest.of(Math.max(page, 0), 15, Sort.by("id").descending())));
        model.addAttribute("q", keyword);
        model.addAttribute("category", category);
        return "admin/products";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new ProductForm());
        return "admin/product-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product p = productRepository.findById(id).orElseThrow();
        model.addAttribute("form", ProductForm.from(p));
        return "admin/product-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ProductForm form, BindingResult binding,
                       @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                       RedirectAttributes ra) {
        if (binding.hasErrors()) {
            return "admin/product-form";
        }
        Product p = form.getId() == null ? new Product() : productRepository.findById(form.getId()).orElseThrow();
        p.setName(form.getName().trim());
        p.setDescription(form.getDescription());
        p.setPrice(form.getPrice());
        p.setStock(form.getStock());
        p.setActive(form.isActive());
        p.setCategory(categoryRepository.findById(form.getCategoryId()).orElse(null));
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                p.setImageUrl(storage.storeImage(imageFile));
            } catch (BusinessException e) {
                binding.reject("image", e.getMessage());
                return "admin/product-form";
            }
        }
        productRepository.save(p);
        ra.addFlashAttribute("success", "Đã lưu sản phẩm \"" + p.getName() + "\"");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        Product p = productRepository.findById(id).orElseThrow();
        p.setActive(!p.isActive());
        productRepository.save(p);
        ra.addFlashAttribute("success", (p.isActive() ? "Đã hiện " : "Đã ẩn ") + "\"" + p.getName() + "\"");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            productRepository.deleteById(id);
            ra.addFlashAttribute("success", "Đã xóa sản phẩm");
        } catch (DataIntegrityViolationException e) {
            // deleteById chay trong transaction rieng; loi khoa ngoai bao ra khi commit.
            // San pham da nam trong don hang -> khong xoa duoc, goi y an di
            ra.addFlashAttribute("error", "Sản phẩm đã có trong đơn hàng, không thể xóa. Hãy dùng nút Ẩn.");
        }
        return "redirect:/admin/products";
    }
}