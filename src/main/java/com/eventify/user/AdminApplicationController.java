package com.eventify.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/applications")
public class AdminApplicationController {

    private final OrganizerApplicationService applicationService;

    public AdminApplicationController(OrganizerApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("applications", applicationService.findAll());
        model.addAttribute("pendingCount", applicationService.countPending());
        return "admin/applications";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            OrganizerApplication application = applicationService.approve(id);
            redirectAttributes.addFlashAttribute("success", application.getUser().getEmail()
                    + " artık organizatör. Açık oturumu kapatıldı, yeniden girişte organizatör paneli açılacak.");
        } catch (ApplicationException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/applications";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam(required = false) String note,
                         RedirectAttributes redirectAttributes) {
        try {
            OrganizerApplication application = applicationService.reject(id, note);
            redirectAttributes.addFlashAttribute("success",
                    application.getUser().getEmail() + " kullanıcısının başvurusu reddedildi.");
        } catch (ApplicationException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/applications";
    }
}
