package com.eventify.user;

import com.eventify.event.Provinces;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/me/organizer-application")
public class OrganizerApplicationController {

    private final OrganizerApplicationService applicationService;

    public OrganizerApplicationController(OrganizerApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public String page(Authentication authentication, Model model) {
        model.addAttribute("form", applicationService.newForm(authentication.getName()));
        return render(authentication, model);
    }

    @PostMapping
    public String apply(@Valid @ModelAttribute("form") OrganizerApplicationForm form,
                        BindingResult result,
                        Authentication authentication,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return render(authentication, model);
        }
        try {
            applicationService.apply(authentication.getName(), form);
        } catch (ApplicationException e) {
            model.addAttribute("error", e.getMessage());
            return render(authentication, model);
        }
        redirectAttributes.addFlashAttribute("success",
                "Başvurun alındı. Admin onayladığında hesabın organizatör hesabına dönüşecek.");
        return "redirect:/me/organizer-application";
    }

    private String render(Authentication authentication, Model model) {
        List<OrganizerApplication> applications = applicationService.findForUser(authentication.getName());
        model.addAttribute("applications", applications);
        model.addAttribute("hasPending", applications.stream().anyMatch(OrganizerApplication::isPending));
        model.addAttribute("provinces", Provinces.ALL);
        return "user/organizer-application";
    }
}
