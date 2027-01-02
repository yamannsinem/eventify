package com.eventify.event;

import com.eventify.follow.FollowService;
import com.eventify.follow.WaitlistService;
import com.eventify.ticket.TicketService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.Set;

@Controller
public class EventController {

    private final EventService eventService;
    private final CatalogService catalogService;
    private final TicketService ticketService;
    private final FollowService followService;
    private final WaitlistService waitlistService;

    public EventController(EventService eventService, CatalogService catalogService, TicketService ticketService,
                           FollowService followService, WaitlistService waitlistService) {
        this.eventService = eventService;
        this.catalogService = catalogService;
        this.ticketService = ticketService;
        this.followService = followService;
        this.waitlistService = waitlistService;
    }

    @GetMapping("/events")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String city,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) String when,
                       @RequestParam(defaultValue = "false") boolean free,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(defaultValue = "0") int page,
                       Authentication authentication,
                       HttpServletRequest request,
                       Model model) {
        EventSearch search = new EventSearch(q, city, category, when, free, from, to);
        catalogService.findCategoryByName(category).ifPresent(found -> {
            model.addAttribute("category", found);
            model.addAttribute("followsCategory",
                    isCustomer(authentication) && followService.followsCategory(authentication.getName(), found.getId()));
        });
        model.addAttribute("search", search);
        Page<Event> results = eventService.search(search, page);
        model.addAttribute("events", results.getContent());
        model.addAttribute("page", results);
        model.addAttribute("prevUrl", pageUrl(request, results.getNumber() - 1));
        model.addAttribute("nextUrl", pageUrl(request, results.getNumber() + 1));
        model.addAttribute("categories", catalogService.findCategories());
        model.addAttribute("cityOptions", eventService.cityCounts());
        return "events/list";
    }

    @GetMapping("/events/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        Event event = eventService.findById(id);
        Set<String> takenSeats = ticketService.takenSeats(id);
        boolean salesOpen = event.getStartsAt().isAfter(ticketService.now());
        boolean customer = isCustomer(authentication);
        model.addAttribute("event", event);
        model.addAttribute("takenSeats", takenSeats);
        model.addAttribute("remaining", event.getVenue().getCapacity() - takenSeats.size());
        model.addAttribute("salesOpen", salesOpen);
        model.addAttribute("canBuy", salesOpen && customer);
        model.addAttribute("isOwner", authentication != null
                && event.getOrganizer().getEmail().equalsIgnoreCase(authentication.getName()));
        model.addAttribute("favorite", customer && followService.isFavorite(authentication.getName(), id));
        model.addAttribute("onWaitlist", customer && waitlistService.isWaiting(id, authentication.getName()));
        model.addAttribute("followsArtist", customer && followService.followsArtist(authentication.getName(), event.getArtist().getId()));
        return "events/detail";
    }

    @GetMapping("/artists/{id}")
    public String artist(@PathVariable Long id, Authentication authentication, Model model) {
        model.addAttribute("artist", catalogService.findArtist(id));
        model.addAttribute("followerCount", followService.followerCount(id));
        model.addAttribute("followsArtist", isCustomer(authentication) && followService.followsArtist(authentication.getName(), id));
        model.addAttribute("events", eventService.upcomingByArtist(id));
        return "events/artist";
    }

    private static String pageUrl(HttpServletRequest request, int page) {
        UriComponentsBuilder url = UriComponentsBuilder.fromPath("/events");
        request.getParameterMap().forEach((name, values) -> {
            if (!name.equals("page")) {
                url.queryParam(name, (Object[]) values);
            }
        });
        return url.queryParam("page", page).encode().build().toUriString();
    }

    private static boolean isCustomer(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_USER"));
    }
}
