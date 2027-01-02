package com.eventify.user;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegistrationRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationRequest form, BindingResult result) {
        if (result.hasErrors()) {
            boolean mismatch = form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword());
            if (mismatch && !result.hasFieldErrors("confirmPassword")) {
                result.rejectValue("confirmPassword", "password.mismatch", new PasswordMismatchException().getMessage());
            }
            return "auth/register";
        }
        try {
            userService.register(form);
        } catch (PasswordMismatchException e) {
            result.rejectValue("confirmPassword", "password.mismatch", e.getMessage());
            return "auth/register";
        } catch (EmailAlreadyUsedException e) {
            result.rejectValue("email", "email.duplicate", "Bu e-posta adresi zaten kullanılıyor");
            return "auth/register";
        }
        return "redirect:/login?registered";
    }
}
