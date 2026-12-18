package vn.learning.shop.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.learning.shop.dto.CheckoutForm;
import vn.learning.shop.entity.ShopOrder;
import vn.learning.shop.repository.AppUserRepository;
import vn.learning.shop.repository.OrderRepository;
import vn.learning.shop.service.BusinessException;
import vn.learning.shop.service.CartLine;
import vn.learning.shop.service.CartService;
import vn.learning.shop.service.OrderService;

import java.security.Principal;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/** Thanh toan va xem don hang cua khach (yeu cau dang nhap). */
@Controller
public class OrderController {

    private final CartService cart;
    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final AppUserRepository userRepository;

    public OrderController(CartService cart, OrderService orderService,
                           OrderRepository orderRepository, AppUserRepository userRepository) {
        this.cart = cart;
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/checkout")
    public String checkoutForm(Model model, Principal principal) {
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }
        CheckoutForm form = new CheckoutForm();
        userRepository.findByUsername(principal.getName()).ifPresent(u -> form.setReceiverName(u.getFullName()));
        model.addAttribute("form", form);
        addCart(model);
        return "shop/checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@Valid @ModelAttribute("form") CheckoutForm form, BindingResult binding,
                           Model model, Principal principal, RedirectAttributes ra) {
        List<CartLine> lines = cart.getLines();
        if (binding.hasErrors()) {
            addCart(model);
            return "shop/checkout";
        }
        try {
            ShopOrder order = orderService.placeOrder(principal.getName(), form, lines);
            cart.clear();
            ra.addFlashAttribute("success", "Đặt hàng thành công! Mã đơn #" + order.getId());
            return "redirect:/orders/" + order.getId();
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            addCart(model);
            return "shop/checkout";
        }
    }

    @GetMapping("/orders")
    public String myOrders(Model model, Principal principal) {
        model.addAttribute("orders", orderRepository.findByUserUsernameOrderByCreatedAtDesc(principal.getName()));
        return "shop/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model, Principal principal) {
        // Chi xem duoc don cua chinh minh
        ShopOrder order = orderRepository.findWithItemsById(id)
                .filter(o -> o.getUser().getUsername().equals(principal.getName()))
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Không tìm thấy đơn hàng"));
        model.addAttribute("order", order);
        return "shop/order-detail";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        try {
            orderService.cancelByCustomer(id, principal.getName());
            ra.addFlashAttribute("success", "Đã hủy đơn #" + id);
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    private void addCart(Model model) {
        List<CartLine> lines = cart.getLines();
        model.addAttribute("lines", lines);
        model.addAttribute("total", CartService.total(lines));
    }
}