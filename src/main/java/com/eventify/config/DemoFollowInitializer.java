package com.eventify.config;

import com.eventify.event.ArtistRepository;
import com.eventify.event.CategoryRepository;
import com.eventify.event.EventRepository;
import com.eventify.follow.FollowService;
import com.eventify.follow.NotificationService;
import com.eventify.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@Order(3)
public class DemoFollowInitializer implements CommandLineRunner {

    private static final String DEMO_USER = "user@eventify.local";

    private final UserRepository userRepository;
    private final ArtistRepository artistRepository;
    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final FollowService followService;
    private final NotificationService notificationService;

    public DemoFollowInitializer(UserRepository userRepository, ArtistRepository artistRepository,
                                 CategoryRepository categoryRepository, EventRepository eventRepository,
                                 FollowService followService, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.artistRepository = artistRepository;
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.followService = followService;
        this.notificationService = notificationService;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByEmailIgnoreCase(DEMO_USER).isEmpty()
                || !followService.followedArtists(DEMO_USER).isEmpty()
                || !followService.followedCategories(DEMO_USER).isEmpty()) {
            return;
        }
        artistRepository.findFirstByNameIgnoreCase("Gri Kuşlar")
                .ifPresent(artist -> followService.followArtist(DEMO_USER, artist.getId()));
        artistRepository.findFirstByNameIgnoreCase("Deniz Aksoy")
                .ifPresent(artist -> followService.followArtist(DEMO_USER, artist.getId()));
        categoryRepository.findFirstByNameIgnoreCase("Tiyatro")
                .ifPresent(category -> followService.followCategory(DEMO_USER, category.getId()));
        eventRepository.findFirstByTitleIgnoreCase("Trabzon Rock Gecesi").ifPresent(notificationService::notifyFollowers);
        eventRepository.findFirstByTitleIgnoreCase("Akustik Akşam: Deniz Aksoy").ifPresent(notificationService::notifyFollowers);
        eventRepository.findFirstByTitleIgnoreCase("Kuğu Gölü")
                .ifPresent(event -> followService.toggleFavorite(DEMO_USER, event.getId()));
    }
}
