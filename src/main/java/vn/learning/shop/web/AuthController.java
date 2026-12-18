package vn.learning.shop.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.learning.shop.dto.RegisterForm;
import vn.learning.shop.service.UserService;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** Spring Security tu xu ly POST /login; ta chi can tra ve trang form. */
    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult binding,
                           RedirectAttributes ra) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            binding.rejectValue("confirmPassword", "mismatch", "Mật khẩu nhập lại không khớp");
        }
        if (form.getUsername() != null && !form.getUsername().isBlank() && userService.usernameTaken(form.getUsername())) {
            binding.rejectValue("username", "taken", "Tên đăng nhập đã có người dùng");
        }
        if (binding.hasErrors()) {
            return "auth/register";
        }
        userService.register(form);
        ra.addFlashAttribute("success", "Đăng ký thành công, mời bạn đăng nhập");
        return "redirect:/login";
    }
}