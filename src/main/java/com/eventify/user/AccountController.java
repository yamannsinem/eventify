package com.eventify.user;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.Duration;

@Controller
@RequestMapping("/me")
public class AccountController {

    private final AccountService accountService;
    private final AvatarService avatarService;

    public AccountController(AccountService accountService, AvatarService avatarService) {
        this.accountService = accountService;
        this.avatarService = avatarService;
    }

    @GetMapping("/profile")
    public String profilePage(Authentication authentication, Model model) {
        User user = accountService.getByEmail(authentication.getName());
        model.addAttribute("currentUser", user);
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", ProfileUpdateRequest.from(user));
        }
        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("form") ProfileUpdateRequest form,
                                BindingResult result,
                                Authentication authentication,
                                HttpServletRequest request,
                                Model model,
                                RedirectAttributes redirectAttributes) throws ServletException {
        if (result.hasErrors()) {
            model.addAttribute("currentUser", accountService.getByEmail(authentication.getName()));
            return "user/profile";
        }

        boolean emailChanged;
        try {
            emailChanged = accountService.updateProfile(authentication.getName(), form);
        } catch (EmailAlreadyUsedException e) {
            result.rejectValue("email", "email.duplicate", "Bu e-posta adresi başka bir hesapta kullanılıyor");
            model.addAttribute("currentUser", accountService.getByEmail(authentication.getName()));
            return "user/profile";
        }

        if (emailChanged) {
            request.logout();
            return "redirect:/login?emailChanged";
        }
        redirectAttributes.addFlashAttribute("success", "Profil bilgilerin güncellendi.");
        return "redirect:/me/profile";
    }

    @PostMapping("/avatar")
    public String uploadAvatar(@RequestParam("photo") MultipartFile photo,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) throws IOException {
        try {
            avatarService.upload(authentication.getName(), photo.getBytes());
            redirectAttributes.addFlashAttribute("success", "Profil fotoğrafın güncellendi.");
        } catch (AvatarException e) {
            redirectAttributes.addFlashAttribute("avatarError", e.getMessage());
        }
        return "redirect:/me/profile";
    }

    @PostMapping("/avatar/remove")
    public String removeAvatar(Authentication authentication, RedirectAttributes redirectAttributes) {
        avatarService.remove(authentication.getName());
        redirectAttributes.addFlashAttribute("success", "Profil fotoğrafın kaldırıldı.");
        return "redirect:/me/profile";
    }

    @GetMapping("/avatar")
    @ResponseBody
    public ResponseEntity<byte[]> avatar(Authentication authentication) {
        return avatarService.find(authentication.getName())
                .map(avatar -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(avatar.getContentType()))
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePrivate())
                        .body(avatar.getData()))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/password")
    public String passwordPage(Authentication authentication, Model model) {
        model.addAttribute("currentUser", accountService.getByEmail(authentication.getName()));
        model.addAttribute("passwordForm", new PasswordChangeRequest());
        return "user/password";
    }

    @PostMapping("/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordChangeRequest form,
                                 BindingResult result,
                                 Authentication authentication,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (!result.hasErrors()) {
            try {
                accountService.changePassword(authentication.getName(), form);
                redirectAttributes.addFlashAttribute("success", "Şifren değiştirildi.");
                return "redirect:/me/password";
            } catch (InvalidCurrentPasswordException e) {
                result.rejectValue("currentPassword", "password.invalid", "Mevcut şifren hatalı");
            } catch (PasswordMismatchException e) {
                result.rejectValue("confirmNewPassword", "password.mismatch", "Yeni şifreler eşleşmiyor");
            } catch (SamePasswordException e) {
                result.rejectValue("newPassword", "password.same", "Yeni şifre eskisiyle aynı olamaz");
            }
        }
        model.addAttribute("currentUser", accountService.getByEmail(authentication.getName()));
        return "user/password";
    }
}
