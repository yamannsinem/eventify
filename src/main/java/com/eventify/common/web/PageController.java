package com.eventify.common.web;

import com.eventify.contact.ContactService;
import com.eventify.event.EventService;
import com.eventify.follow.FollowService;
import com.eventify.user.OrganizerApplicationService;
import com.eventify.user.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PageController {

    private final UserRepository userRepository;
    private final ContactService contactService;
    private final EventService eventService;
    private final FollowService followService;
    private final OrganizerApplicationService applicationService;

    public PageController(UserRepository userRepository, ContactService contactService, EventService eventService,
                          FollowService followService, OrganizerApplicationService applicationService) {
        this.userRepository = userRepository;
        this.contactService = contactService;
        this.eventService = eventService;
        this.followService = followService;
        this.applicationService = applicationService;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("upcomingEvents", eventService.upcoming(9));
        model.addAttribute("cityOptions", eventService.cityCounts());
        if (authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_USER"))) {
            model.addAttribute("forYou", followService.feed(authentication.getName()).stream().limit(5).toList());
        }
        return "index";
    }

    @GetMapping("/destek")
    public String support() {
        return "support/destek";
    }

    @GetMapping("/kvkk")
    public String kvkk() {
        return "support/kvkk";
    }

    @GetMapping("/admin")
    public String adminPanel(Authentication authentication, Model model) {
        addCurrentUser(authentication, model);
        model.addAttribute("unreadMessages", contactService.countUnread());
        model.addAttribute("pendingApplications", applicationService.countPending());
        return "admin/dashboard";
    }

    @GetMapping("/organizer")
    public String organizerPanel(Authentication authentication, Model model) {
        addCurrentUser(authentication, model);
        return "organizer/dashboard";
    }

    @GetMapping("/me")
    public String userPanel(Authentication authentication, Model model) {
        addCurrentUser(authentication, model);
        applicationService.findForUser(authentication.getName()).stream().findFirst()
                .ifPresent(application -> model.addAttribute("latestApplication", application));
        return "user/dashboard";
    }

    @RequestMapping("/403")
    public String accessDenied() {
        return "error/403";
    }

    private void addCurrentUser(Authentication authentication, Model model) {
        userRepository.findByEmailIgnoreCase(authentication.getName())
                .ifPresent(user -> model.addAttribute("currentUser", user));
    }
}
