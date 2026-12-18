package vn.learning.shop.web.admin;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.learning.shop.entity.OrderStatus;
import vn.learning.shop.repository.AppUserRepository;
import vn.learning.shop.repository.OrderRepository;
import vn.learning.shop.repository.ProductRepository;

@Controller
public class AdminDashboardController {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AppUserRepository userRepository;

    public AdminDashboardController(OrderRepository orderRepository, ProductRepository productRepository,
                                    AppUserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("revenue", orderRepository.sumRevenue());
        model.addAttribute("orderCount", orderRepository.count());
        model.addAttribute("pendingCount", orderRepository.countByStatus(OrderStatus.PENDING));
        model.addAttribute("productCount", productRepository.count());
        model.addAttribute("outOfStock", productRepository.countByStockLessThanEqual(0));
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("recentOrders", orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 5)).getContent());
        return "admin/dashboard";
    }
}