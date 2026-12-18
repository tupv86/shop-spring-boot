package vn.learning.shop.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.learning.shop.entity.VnpayTransaction;

import java.util.List;
import java.util.Optional;

public interface VnpayTransactionRepository extends JpaRepository<VnpayTransaction, Long> {

    @EntityGraph(attributePaths = {"order", "order.user"})
    Optional<VnpayTransaction> findByTxnRef(String txnRef);

    List<VnpayTransaction> findByOrderIdOrderByCreatedAtDesc(Long orderId);
}