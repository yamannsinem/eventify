package com.eventify.config;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
import com.eventify.follow.FollowService;
import com.eventify.follow.NotificationService;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketRepository;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

@Component
@Profile("!test")
@Order(3)
public class DemoFollowInitializer implements CommandLineRunner {

    private static final String DEMO_USER = "user@eventify.local";
    private static final String SOLD_OUT_TITLE = "Hasan Can Kaya Kulis Gecesi";

    private final UserRepository userRepository;
    private final ArtistRepository artistRepository;
    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final FollowService followService;
    private final NotificationService notificationService;
    private final VenueRepository venueRepository;
    private final TicketRepository ticketRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoFollowInitializer(UserRepository userRepository, ArtistRepository artistRepository,
                                 CategoryRepository categoryRepository, EventRepository eventRepository,
                                 FollowService followService, NotificationService notificationService,
                                 VenueRepository venueRepository, TicketRepository ticketRepository,
                                 PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.artistRepository = artistRepository;
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.followService = followService;
        this.notificationService = notificationService;
        this.venueRepository = venueRepository;
        this.ticketRepository = ticketRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        soldOutEvent();
        if (userRepository.findByEmailIgnoreCase(DEMO_USER).isEmpty()
                || !followService.followedArtists(DEMO_USER).isEmpty()
                || !followService.followedCategories(DEMO_USER).isEmpty()) {
            return;
        }
        artistRepository.findFirstByNameIgnoreCase("Murat Boz")
                .ifPresent(artist -> followService.followArtist(DEMO_USER, artist.getId()));
        artistRepository.findFirstByNameIgnoreCase("Emircan İğrek")
                .ifPresent(artist -> followService.followArtist(DEMO_USER, artist.getId()));
        categoryRepository.findFirstByNameIgnoreCase("Tiyatro")
                .ifPresent(category -> followService.followCategory(DEMO_USER, category.getId()));
        eventRepository.findFirstByTitleIgnoreCase("Murat Boz İzmir").ifPresent(notificationService::notifyFollowers);
        eventRepository.findFirstByTitleIgnoreCase("Emircan İğrek Ankara").ifPresent(notificationService::notifyFollowers);
        eventRepository.findFirstByTitleIgnoreCase("Kuğu Gölü")
                .ifPresent(event -> followService.toggleFavorite(DEMO_USER, event.getId()));
    }

    private void soldOutEvent() {
        Optional<User> demoUser = userRepository.findByEmailIgnoreCase(DEMO_USER);
        Optional<User> organizer = userRepository.findByEmailIgnoreCase("organizer@eventify.local");
        Optional<Artist> artist = artistRepository.findFirstByNameIgnoreCase("Hasan Can Kaya");
        Optional<Category> category = categoryRepository.findFirstByNameIgnoreCase("Stand-up");
        if (demoUser.isEmpty() || organizer.isEmpty() || artist.isEmpty() || category.isEmpty()
                || eventRepository.findFirstByTitleIgnoreCase(SOLD_OUT_TITLE).isPresent()) {
            return;
        }
        User holder = userRepository.findByEmailIgnoreCase("kulis@eventify.local")
                .orElseGet(() -> userRepository.save(new User("Kulis Seyircisi", "kulis@eventify.local",
                        passwordEncoder.encode(UUID.randomUUID().toString()), Role.USER)));
        Venue venue = venueRepository.findFirstByNameIgnoreCase("Kulis Sahne")
                .orElseGet(() -> venueRepository.save(new Venue("Kulis Sahne", "İstanbul", 2, 8)));
        LocalDateTime now = LocalDateTime.now();
        Event event = new Event(SOLD_OUT_TITLE, "Hasan Can Kaya'dan 16 kişilik küçük bir salonda yeni malzeme denemesi. Bütün biletler satıldı.",
                category.get(), artist.get(), venue, organizer.get(),
                LocalDate.now().plusDays(9).atTime(LocalTime.of(21, 30)), 1200);
        event.setImageName("standup-neon.jpg");
        eventRepository.save(event);
        List<Ticket> tickets = new ArrayList<>();
        for (String seat : venue.getRowLabels().stream()
                .flatMap(row -> IntStream.rangeClosed(1, venue.getSeatsPerRow()).mapToObj(n -> row + n)).toList()) {
            Ticket ticket = new Ticket(event, seat.equals("B8") ? demoUser.get() : holder, seat, now, now);
            ticket.markPaid("EVT-KULIS" + seat, now);
            tickets.add(ticket);
        }
        ticketRepository.saveAll(tickets);
    }
}
