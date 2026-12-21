package com.eventify.contact;

import com.eventify.user.User;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/iletisim")
    public String form(Model model) {
        ContactRequest form = new ContactRequest();
        if (model.getAttribute("navUser") instanceof User user) {
            form.setName(user.getFullName());
            form.setEmail(user.getEmail());
        }
        model.addAttribute("form", form);
        return "support/iletisim";
    }

    @PostMapping("/iletisim")
    public String send(@Valid @ModelAttribute("form") ContactRequest form,
                       BindingResult result,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "support/iletisim";
        }
        contactService.send(form);
        redirectAttributes.addFlashAttribute("success", "Mesajın bize ulaştı, en kısa sürede dönüş yapacağız.");
        return "redirect:/iletisim";
    }
}
