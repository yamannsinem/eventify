package com.eventify.user;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final UserSessions userSessions;

    public AdminUserController(AdminUserService adminUserService, UserSessions userSessions) {
        this.adminUserService = adminUserService;
        this.userSessions = userSessions;
    }

    @GetMapping
    public String list(Authentication authentication, Model model) {
        model.addAttribute("users", adminUserService.findAll());
        model.addAttribute("roles", Role.values());
        model.addAttribute("currentEmail", authentication.getName());
        return "admin/users";
    }

    @PostMapping("/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam Role role,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = adminUserService.changeRole(id, role, authentication.getName());
            userSessions.end(user.getEmail());
            redirectAttributes.addFlashAttribute("success",
                    user.getEmail() + " kullanıcısının rolü " + role + " olarak güncellendi.");
        } catch (SelfModificationException | UserNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/lock")
    public String lock(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        return updateLock(id, true, authentication, redirectAttributes);
    }

    @PostMapping("/{id}/unlock")
    public String unlock(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        return updateLock(id, false, authentication, redirectAttributes);
    }

    private String updateLock(Long id, boolean locked, Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            User user = adminUserService.setLocked(id, locked, authentication.getName());
            if (locked) {
                userSessions.end(user.getEmail());
            }
            redirectAttributes.addFlashAttribute("success",
                    user.getEmail() + (locked ? " hesabı kilitlendi." : " hesabının kilidi açıldı."));
        } catch (SelfModificationException | UserNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
