package com.eventify.common.web;

import com.eventify.contact.ContactService;
import com.eventify.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    private final UserRepository userRepository;
    private final ContactService contactService;

    public PageController(UserRepository userRepository, ContactService contactService) {
        this.userRepository = userRepository;
        this.contactService = contactService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/destek")
    public String support() {
        return "support/destek";
    }

    @GetMapping("/admin")
    public String adminPanel(Authentication authentication, Model model) {
        addCurrentUser(authentication, model);
        model.addAttribute("unreadMessages", contactService.countUnread());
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
