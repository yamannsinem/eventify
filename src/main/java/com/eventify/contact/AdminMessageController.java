package com.eventify.contact;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/messages")
public class AdminMessageController {

    private final ContactService contactService;

    public AdminMessageController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("messages", contactService.findAll());
        model.addAttribute("unreadCount", contactService.countUnread());
        return "admin/messages";
    }

    @PostMapping("/{id}/read")
    public String markAsRead(@PathVariable Long id) {
        contactService.markAsRead(id);
        return "redirect:/admin/messages";
    }
}
