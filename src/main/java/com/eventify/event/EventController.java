package com.eventify.event;

import com.eventify.ticket.TicketService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

@Controller
public class EventController {

    private final EventService eventService;
    private final CatalogService catalogService;
    private final TicketService ticketService;

    public EventController(EventService eventService, CatalogService catalogService, TicketService ticketService) {
        this.eventService = eventService;
        this.catalogService = catalogService;
        this.ticketService = ticketService;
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
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        Event event = eventService.findById(id);
        Set<String> takenSeats = ticketService.takenSeats(id);
        boolean salesOpen = event.getStartsAt().isAfter(ticketService.now());
        boolean customer = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_USER"));
        model.addAttribute("event", event);
        model.addAttribute("takenSeats", takenSeats);
        model.addAttribute("remaining", event.getVenue().getCapacity() - takenSeats.size());
        model.addAttribute("salesOpen", salesOpen);
        model.addAttribute("canBuy", salesOpen && customer);
        model.addAttribute("isOwner", authentication != null
                && event.getOrganizer().getEmail().equalsIgnoreCase(authentication.getName()));
        return "events/detail";
    }

    @GetMapping("/artists/{id}")
    public String artist(@PathVariable Long id, Model model) {
        model.addAttribute("artist", catalogService.findArtist(id));
        model.addAttribute("events", eventService.upcomingByArtist(id));
        return "events/artist";
    }
}
