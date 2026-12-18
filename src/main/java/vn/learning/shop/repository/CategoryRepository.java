package vn.learning.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.learning.shop.entity.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
}