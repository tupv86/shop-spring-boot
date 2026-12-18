package vn.learning.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.learning.shop.entity.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}