package vn.learning.shop.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.learning.shop.service.CartLine;
import vn.learning.shop.service.CartService;

import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cart;

    public CartController(CartService cart) {
        this.cart = cart;
    }

    @GetMapping
    public String view(Model model) {
        List<CartLine> lines = cart.getLines();
        model.addAttribute("lines", lines);
        model.addAttribute("total", CartService.total(lines));
        return "shop/cart";
    }

    /** Pattern Post/Redirect/Get: POST xong thi redirect, F5 khong bi gui lai form. */
    @PostMapping("/add")
    public String add(@RequestParam Long productId,
                      @RequestParam(defaultValue = "1") int quantity,
                      @RequestParam(required = false) String redirect,
                      RedirectAttributes ra) {
        String error = cart.add(productId, quantity);
        if (error != null) {
            ra.addFlashAttribute("error", error);
        } else {
            ra.addFlashAttribute("success", "Đã thêm vào giỏ hàng");
        }
        // Chi cho phep redirect noi bo (bat dau bang "/" nhung khong phai "//") de tranh open-redirect
        if (redirect != null && redirect.startsWith("/") && !redirect.startsWith("//")) {
            return "redirect:" + redirect;
        }
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long productId, @RequestParam int quantity) {
        cart.update(productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam Long productId) {
        cart.remove(productId);
        return "redirect:/cart";
    }
}