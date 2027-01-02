package com.eventify.event;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/organizer")
public class OrganizerCatalogController {

    private final CatalogService catalogService;

    public OrganizerCatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/artists")
    public String artists(Model model) {
        model.addAttribute("form", new ArtistForm());
        return artistsPage(model);
    }

    @PostMapping("/artists")
    public String createArtist(@Valid @ModelAttribute("form") ArtistForm form,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return artistsPage(model);
        }
        try {
            Artist artist = catalogService.createArtist(form);
            redirectAttributes.addFlashAttribute("success", artist.getName() + " eklendi.");
        } catch (DuplicateNameException e) {
            result.rejectValue("name", "name.duplicate", e.getMessage());
            return artistsPage(model);
        }
        return "redirect:/organizer/artists";
    }

    @GetMapping("/venues")
    public String venues(Model model) {
        model.addAttribute("form", new VenueForm());
        return venuesPage(model);
    }

    @PostMapping("/venues")
    public String createVenue(@Valid @ModelAttribute("form") VenueForm form,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (!result.hasFieldErrors("city") && !Provinces.contains(form.getCity())) {
            result.rejectValue("city", "province", "Listeden bir il seçin");
        }
        if (result.hasErrors()) {
            return venuesPage(model);
        }
        Venue venue = catalogService.createVenue(form);
        redirectAttributes.addFlashAttribute("success", venue.getName() + " eklendi.");
        return "redirect:/organizer/venues";
    }

    private String artistsPage(Model model) {
        model.addAttribute("artists", catalogService.findArtists());
        return "organizer/artists";
    }

    private String venuesPage(Model model) {
        model.addAttribute("venues", catalogService.findVenues());
        model.addAttribute("provinces", Provinces.ALL);
        return "organizer/venues";
    }
}
