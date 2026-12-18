package vn.learning.shop.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import vn.learning.shop.entity.AppUser;
import vn.learning.shop.repository.AppUserRepository;

/** Spring Security goi lop nay khi dang nhap de lay tai khoan tu DB. */
@Service
public class ShopUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public ShopUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser u = userRepository.findByUsername(username.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Sai tên đăng nhập"));
        return User.withUsername(u.getUsername())
                .password(u.getPasswordHash())
                .roles(u.getRole().name())
                .build();
    }
}