package com.eventify.event;

import com.eventify.follow.NotificationService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizer/events")
public class OrganizerEventController {

    private final EventService eventService;
    private final CatalogService catalogService;
    private final NotificationService notificationService;

    public OrganizerEventController(EventService eventService, CatalogService catalogService,
                                    NotificationService notificationService) {
        this.eventService = eventService;
        this.catalogService = catalogService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public String list(Authentication authentication, Model model) {
        model.addAttribute("events", eventService.findForManager(authentication.getName(), false));
        return "organizer/events";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new EventForm());
        return showForm(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") EventForm form,
                         BindingResult result,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return showForm(model, null);
        }
        Event event = eventService.create(form, authentication.getName());
        int notified = notificationService.notifyFollowers(event);
        redirectAttributes.addFlashAttribute("success", event.getTitle() + " etkinliği oluşturuldu, "
                + notified + " takipçiye bildirim gönderildi.");
        return "redirect:/organizer/events";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Authentication authentication, Model model) {
        Event event = eventService.findManageable(id, authentication.getName(), false);
        model.addAttribute("form", EventForm.from(event));
        return showForm(model, id);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") EventForm form,
                         BindingResult result,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        eventService.findManageable(id, authentication.getName(), false);
        if (result.hasErrors()) {
            return showForm(model, id);
        }
        Event event = eventService.update(id, form, authentication.getName(), false);
        redirectAttributes.addFlashAttribute("success", event.getTitle() + " etkinliği güncellendi.");
        return "redirect:/organizer/events";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            eventService.delete(id, authentication.getName(), false);
            redirectAttributes.addFlashAttribute("success", "Etkinlik silindi.");
        } catch (EventHasTicketsException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/organizer/events";
    }

    private String showForm(Model model, Long eventId) {
        model.addAttribute("eventId", eventId);
        model.addAttribute("categories", catalogService.findCategories());
        model.addAttribute("artists", catalogService.findArtists());
        model.addAttribute("venues", catalogService.findVenues());
        model.addAttribute("images", CatalogService.IMAGES);
        return "organizer/event-form";
    }
}
