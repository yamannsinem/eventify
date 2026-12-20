package com.eventify.common.web;

import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavigationAdvice {

    private final UserRepository userRepository;

    public NavigationAdvice(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute("navUser")
    public User navUser(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }
}
