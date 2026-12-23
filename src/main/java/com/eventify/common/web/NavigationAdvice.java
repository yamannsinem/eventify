package com.eventify.common.web;

import com.eventify.follow.NotificationService;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavigationAdvice {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public NavigationAdvice(UserRepository userRepository, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @ModelAttribute("navUser")
    public User navUser(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }

    @ModelAttribute("navUnread")
    public Long navUnread(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities().stream()
                .noneMatch(authority -> authority.getAuthority().equals("ROLE_USER"))) {
            return null;
        }
        return notificationService.unreadCount(authentication.getName());
    }
}
