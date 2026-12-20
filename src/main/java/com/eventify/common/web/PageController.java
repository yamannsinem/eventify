package com.eventify.common.web;

import com.eventify.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class PageController {

    private final UserRepository userRepository;

    public PageController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        if (roles.contains("ROLE_ADMIN")) {
            return "redirect:/admin";
        }
        if (roles.contains("ROLE_ORGANIZER")) {
            return "redirect:/organizer";
        }
        return "redirect:/me";
    }

    @GetMapping("/admin")
    public String adminPanel(Authentication authentication, Model model) {
        addCurrentUser(authentication, model);
        return "admin/dashboard";
    }

    @GetMapping("/organizer")
    public String organizerPanel(Authentication authentication, Model model) {
        addCurrentUser(authentication, model);
        return "organizer/dashboard";
    }

    @GetMapping("/me")
    public String userPanel(Authentication authentication, Model model) {
        addCurrentUser(authentication, model);
        return "user/dashboard";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "error/403";
    }

    private void addCurrentUser(Authentication authentication, Model model) {
        userRepository.findByEmailIgnoreCase(authentication.getName())
                .ifPresent(user -> model.addAttribute("currentUser", user));
    }
}
