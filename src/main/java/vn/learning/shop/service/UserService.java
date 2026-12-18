package vn.learning.shop.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.learning.shop.dto.RegisterForm;
import vn.learning.shop.entity.AppUser;
import vn.learning.shop.entity.Role;
import vn.learning.shop.repository.AppUserRepository;

@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean usernameTaken(String username) {
        return userRepository.existsByUsername(username.trim().toLowerCase());
    }

    @Transactional
    public AppUser register(RegisterForm form) {
        AppUser user = new AppUser(
                form.getUsername().trim().toLowerCase(),
                passwordEncoder.encode(form.getPassword()),
                form.getFullName().trim(),
                form.getEmail(),
                Role.CUSTOMER);
        return userRepository.save(user);
    }
}