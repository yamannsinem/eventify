package com.eventify.event;

import com.eventify.follow.FollowService;
import com.eventify.review.Review;
import com.eventify.review.ReviewForm;
import com.eventify.review.ReviewService;
import com.eventify.ticket.TicketService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

@Controller
public class EventController {

    private final EventService eventService;
    private final CatalogService catalogService;
    private final TicketService ticketService;
    private final FollowService followService;
    private final ReviewService reviewService;

    public EventController(EventService eventService, CatalogService catalogService, TicketService ticketService,
                           FollowService followService, ReviewService reviewService) {
        this.eventService = eventService;
        this.catalogService = catalogService;
        this.ticketService = ticketService;
        this.followService = followService;
        this.reviewService = reviewService;
    }

    @GetMapping("/events")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String city,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) String when,
                       @RequestParam(defaultValue = "false") boolean free,
                       Authentication authentication,
                       Model model) {
        EventSearch search = new EventSearch(q, city, category, when, free);
        catalogService.findCategoryByName(category).ifPresent(found -> {
            model.addAttribute("category", found);
            model.addAttribute("followsCategory",
                    isCustomer(authentication) && followService.followsCategory(authentication.getName(), found.getId()));
        });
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
        boolean customer = isCustomer(authentication);
        model.addAttribute("event", event);
        model.addAttribute("takenSeats", takenSeats);
        model.addAttribute("remaining", event.getVenue().getCapacity() - takenSeats.size());
        model.addAttribute("salesOpen", salesOpen);
        model.addAttribute("canBuy", salesOpen && customer);
        model.addAttribute("isOwner", authentication != null
                && event.getOrganizer().getEmail().equalsIgnoreCase(authentication.getName()));
        model.addAttribute("favorite", customer && followService.isFavorite(authentication.getName(), id));
        model.addAttribute("followsArtist", customer && followService.followsArtist(authentication.getName(), event.getArtist().getId()));
        List<Review> reviews = reviewService.forEvent(id);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating", reviewService.average(reviews));
        model.addAttribute("canReview", customer && reviewService.canReview(event, authentication.getName()));
        model.addAttribute("reviewForm", new ReviewForm());
        model.addAttribute("currentEmail", authentication != null ? authentication.getName() : null);
        model.addAttribute("isAdmin", hasRole(authentication, "ROLE_ADMIN"));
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

    private static boolean isCustomer(Authentication authentication) {
        return hasRole(authentication, "ROLE_USER");
    }

    private static boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }
}
