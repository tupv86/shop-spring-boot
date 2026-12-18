package vn.learning.shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.learning.shop.entity.OrderStatus;
import vn.learning.shop.entity.ShopOrder;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<ShopOrder, Long> {

    /** @EntityGraph: nap luon user + items trong 1 truy van, tranh LazyInitializationException. */
    @EntityGraph(attributePaths = {"user", "items", "items.product"})
    Optional<ShopOrder> findWithItemsById(Long id);

    List<ShopOrder> findByUserUsernameOrderByCreatedAtDesc(String username);

    @EntityGraph(attributePaths = {"user"})
    Page<ShopOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"user"})
    Page<ShopOrder> findByStatusOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);

    long countByStatus(OrderStatus status);

    @Query("select coalesce(sum(o.totalAmount), 0) from ShopOrder o where o.status <> vn.learning.shop.entity.OrderStatus.CANCELLED")
    long sumRevenue();
}