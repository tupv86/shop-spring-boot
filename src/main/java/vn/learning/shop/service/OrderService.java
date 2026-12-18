package vn.learning.shop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.learning.shop.dto.CheckoutForm;
import vn.learning.shop.entity.*;
import vn.learning.shop.repository.AppUserRepository;
import vn.learning.shop.repository.OrderRepository;
import vn.learning.shop.repository.ProductRepository;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AppUserRepository userRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        AppUserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    /**
     * Tao don hang tu gio. @Transactional: neu co loi giua chung (vd het hang)
     * thi toan bo thay doi (tru kho, tao don) deu bi hoan tac.
     */
    @Transactional
    public ShopOrder placeOrder(String username, CheckoutForm form, List<CartLine> lines) {
        if (lines.isEmpty()) {
            throw new BusinessException("Giỏ hàng đang trống");
        }
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản"));

        ShopOrder order = new ShopOrder();
        order.setUser(user);
        order.setReceiverName(form.getReceiverName().trim());
        order.setPhone(form.getPhone().trim());
        order.setAddress(form.getAddress().trim());
        order.setNote(form.getNote());
        PaymentMethod method = form.getPaymentMethod() != null ? form.getPaymentMethod() : PaymentMethod.COD;
        order.setPaymentMethod(method);
        order.setPaymentStatus(method == PaymentMethod.VNPAY ? PaymentStatus.PENDING : PaymentStatus.UNPAID);

        long total = 0;
        for (CartLine line : lines) {
            // Doc lai san pham trong transaction de kiem tra ton kho moi nhat
            Product p = productRepository.findById(line.product().getId())
                    .orElseThrow(() -> new BusinessException("Sản phẩm không còn tồn tại"));
            if (!p.isActive() || p.getStock() < line.quantity()) {
                throw new BusinessException("Sản phẩm \"" + p.getName() + "\" chỉ còn " + p.getStock() + " trong kho");
            }
            p.setStock(p.getStock() - line.quantity());
            OrderItem item = new OrderItem(p, line.quantity());
            order.addItem(item);
            total += item.getSubtotal();
        }
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    /** Doi trang thai don. Huy don thi tra hang ve kho. */
    @Transactional
    public void changeStatus(Long orderId, OrderStatus newStatus) {
        ShopOrder order = orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng"));
        OrderStatus old = order.getStatus();
        if (old == newStatus) {
            return;
        }
        if (old == OrderStatus.CANCELLED || old == OrderStatus.COMPLETED) {
            throw new BusinessException("Đơn đã " + old.getLabel().toLowerCase() + ", không thể đổi trạng thái");
        }
        if (newStatus == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                if (item.getProduct() != null) {
                    Product p = item.getProduct();
                    p.setStock(p.getStock() + item.getQuantity());
                }
            }
        }
        order.setStatus(newStatus);
    }

    /** Khach tu huy don cua minh khi don con cho xac nhan. */
    @Transactional
    public void cancelByCustomer(Long orderId, String username) {
        ShopOrder order = orderRepository.findWithItemsById(orderId)
                .filter(o -> o.getUser().getUsername().equals(username))
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng"));
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Chỉ hủy được đơn đang chờ xác nhận");
        }
        if (order.isPaid()) {
            throw new BusinessException("Đơn đã thanh toán online, vui lòng liên hệ shop để hủy và hoàn tiền");
        }
        changeStatus(orderId, OrderStatus.CANCELLED);
    }
}