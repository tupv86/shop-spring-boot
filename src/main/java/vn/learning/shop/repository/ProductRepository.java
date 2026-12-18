package vn.learning.shop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.learning.shop.entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Tim san pham theo tu khoa va danh muc. Tham so null = bo qua dieu kien do.
     * onlyActive = true: chi lay san pham dang ban (dung cho cua hang).
     */
    @Query("""
            select p from Product p
            where (:onlyActive = false or p.active = true)
              and (:categoryId is null or p.category.id = :categoryId)
              and (:keyword is null or lower(p.name) like lower(concat('%', :keyword, '%')))
            """)
    Page<Product> search(@Param("keyword") String keyword,
                         @Param("categoryId") Long categoryId,
                         @Param("onlyActive") boolean onlyActive,
                         Pageable pageable);

    List<Product> findTop8ByActiveTrueOrderByCreatedAtDesc();

    List<Product> findTop4ByActiveTrueAndCategoryIdAndIdNot(Long categoryId, Long id);

    long countByCategoryId(Long categoryId);

    long countByStockLessThanEqual(int stock);
}