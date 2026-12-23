package com.eventify.event;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class EventController {

    private final EventService eventService;
    private final CatalogService catalogService;

    public EventController(EventService eventService, CatalogService catalogService) {
        this.eventService = eventService;
        this.catalogService = catalogService;
    }

    @GetMapping("/events")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String city,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) String when,
                       @RequestParam(defaultValue = "false") boolean free,
                       Model model) {
        EventSearch search = new EventSearch(q, city, category, when, free);
        model.addAttribute("search", search);
        model.addAttribute("events", eventService.search(search));
        model.addAttribute("categories", catalogService.findCategories());
        model.addAttribute("cities", catalogService.findCities());
        return "events/list";
    }

    @GetMapping("/events/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("event", eventService.findById(id));
        return "events/detail";
    }

    @GetMapping("/artists/{id}")
    public String artist(@PathVariable Long id, Model model) {
        model.addAttribute("artist", catalogService.findArtist(id));
        model.addAttribute("events", eventService.upcomingByArtist(id));
        return "events/artist";
    }
}
