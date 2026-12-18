package vn.learning.shop.web.admin;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.learning.shop.entity.OrderStatus;
import vn.learning.shop.repository.OrderRepository;
import vn.learning.shop.repository.VnpayTransactionRepository;
import vn.learning.shop.service.BusinessException;
import vn.learning.shop.service.OrderService;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;
    private final VnpayTransactionRepository vnpayTxnRepository;

    public AdminOrderController(OrderRepository orderRepository, OrderService orderService,
                                VnpayTransactionRepository vnpayTxnRepository) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
        this.vnpayTxnRepository = vnpayTxnRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) OrderStatus status,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        var pageable = PageRequest.of(Math.max(page, 0), 15);
        model.addAttribute("page", status == null
                ? orderRepository.findAllByOrderByCreatedAtDesc(pageable)
                : orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable));
        model.addAttribute("status", status);
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderRepository.findWithItemsById(id).orElseThrow());
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("payments", vnpayTxnRepository.findByOrderIdOrderByCreatedAtDesc(id));
        return "admin/order-detail";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam OrderStatus status, RedirectAttributes ra) {
        try {
            orderService.changeStatus(id, status);
            ra.addFlashAttribute("success", "Đã chuyển đơn #" + id + " sang \"" + status.getLabel() + "\"");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }
}