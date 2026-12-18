package vn.learning.shop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Phan quyen:
 *  - Ai cung xem duoc: trang chu, san pham, gio hang, dang ky/dang nhap.
 *  - Phai dang nhap: dat hang, xem don cua minh.
 *  - Chi ADMIN: /admin/** va H2 console.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/products/**", "/cart/**", "/register", "/login", "/error",
                        "/css/**", "/js/**", "/uploads/**", "/favicon.ico").permitAll()
                // VNPAY goi IPN tu server cua ho (khong co phien dang nhap); Return URL chi doc + kiem chu ky
                .requestMatchers("/payment/vnpay/ipn", "/payment/vnpay/return").permitAll()
                .requestMatchers("/admin/**", "/h2-console/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", false)   // false: quay lai trang dang xem do (vd thanh toan)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/?logout")
                .permitAll())
            // H2 console dung iframe va form khong co CSRF token
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(h -> h.frameOptions(f -> f.sameOrigin()));
        return http.build();
    }
}