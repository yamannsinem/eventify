package com.eventify.follow;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/notifications")
    public String list(Authentication authentication, Model model) {
        model.addAttribute("notifications", notificationService.list(authentication.getName()));
        return "follow/notifications";
    }

    @GetMapping("/notifications/{id}/open")
    public String open(@PathVariable Long id, Authentication authentication) {
        Long eventId = notificationService.open(id, authentication.getName());
        return "redirect:/events/" + eventId;
    }

    @PostMapping("/notifications/read-all")
    public String readAll(Authentication authentication, RedirectAttributes redirectAttributes) {
        int count = notificationService.markAllRead(authentication.getName());
        redirectAttributes.addFlashAttribute("info", count + " bildirim okundu olarak işaretlendi.");
        return "redirect:/notifications";
    }
}
