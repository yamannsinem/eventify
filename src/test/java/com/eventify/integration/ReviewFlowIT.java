package com.eventify.integration;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditLogRepository;
import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
import com.eventify.review.Review;
import com.eventify.review.ReviewRepository;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketRepository;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Etkinlik değerlendirme entegrasyon testleri")
class ReviewFlowIT {

    private static final String CUSTOMER = "musteri@eventify.local";
    private static final String OTHER = "diger@eventify.local";
    private static final String ADMIN = "admin@eventify.local";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private UserRepository userRepository;

    private Event pastEvent;
    private Event futureEvent;

    @BeforeEach
    void setUp() {
        cleanUp();
        User organizer = userRepository.save(new User("Ayşe Organizatör", "ayse@eventify.local", "hash", Role.ORGANIZER));
        User customer = userRepository.save(new User("Ali Can Yılmaz", CUSTOMER, "hash", Role.USER));
        userRepository.save(new User("Diğer Müşteri", OTHER, "hash", Role.USER));
        userRepository.save(new User("Admin", ADMIN, "hash", Role.ADMIN));
        Category konser = categoryRepository.save(new Category("Konser", "kategori-konser.jpg"));
        Artist caz = artistRepository.save(new Artist("Gece Yarısı Caz Orkestrası", null));
        Venue liman = venueRepository.save(new Venue("Liman Sahnesi", "İzmir", 5, 10));
        LocalDateTime now = LocalDateTime.now();
        pastEvent = eventRepository.save(new Event("Sonbahar Caz Akşamı", null, konser, caz, liman, organizer, now.minusDays(2), 400));
        futureEvent = eventRepository.save(new Event("Kış Caz Akşamı", null, konser, caz, liman, organizer, now.plusDays(5), 400));
        paidTicket(pastEvent, customer, "A1");
        paidTicket(futureEvent, customer, "A1");
    }

    @AfterEach
    void cleanUp() {
        ticketRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        artistRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Bileti olan müşteri geçmiş etkinliğe puan ve yorum bırakır, yorum etkinlik sayfasında görünür")
    @Tag("F-24")
    void customerWithTicket_reviewsPastEvent() throws Exception {
        mockMvc.perform(get("/events/" + pastEvent.getId()).with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString("id=\"review-form\"")));

        mockMvc.perform(post("/events/" + pastEvent.getId() + "/reviews").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("rating", "5")
                        .param("comment", "Harika bir geceydi."))
                .andExpect(redirectedUrl("/events/" + pastEvent.getId() + "#yorumlar"))
                .andExpect(flash().attribute("reviewSuccess", containsString("eklendi")));

        assertEquals(1, reviewRepository.count());
        mockMvc.perform(get("/events/" + pastEvent.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Harika bir geceydi.")))
                .andExpect(content().string(containsString("Ali Y.")))
                .andExpect(content().string(containsString("id=\"rating-summary\"")));
        mockMvc.perform(get("/events/" + pastEvent.getId()).with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(not(containsString("id=\"review-form\""))));
    }

    @Test
    @DisplayName("Bileti olmayan müşteri değerlendirme yapamaz")
    @Tag("F-24")
    void customerWithoutTicket_cannotReview() throws Exception {
        mockMvc.perform(post("/events/" + pastEvent.getId() + "/reviews").with(csrf())
                        .with(user(OTHER).roles("USER"))
                        .param("rating", "4"))
                .andExpect(redirectedUrl("/events/" + pastEvent.getId() + "#yorumlar"))
                .andExpect(flash().attribute("reviewError", containsString("bileti olan")));

        assertEquals(0, reviewRepository.count());
    }

    @Test
    @DisplayName("Henüz başlamamış etkinlik değerlendirilemez")
    @Tag("F-24")
    void futureEvent_cannotBeReviewed() throws Exception {
        mockMvc.perform(post("/events/" + futureEvent.getId() + "/reviews").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("rating", "5"))
                .andExpect(redirectedUrl("/events/" + futureEvent.getId() + "#yorumlar"))
                .andExpect(flash().attribute("reviewError", containsString("başlamadan")));

        assertEquals(0, reviewRepository.count());
    }

    @ParameterizedTest(name = "puan = {0}")
    @ValueSource(strings = {"0", "6", "abc", ""})
    @DisplayName("1-5 dışındaki veya sayı olmayan puan kabul edilmez")
    @Tag("F-24")
    void invalidRating_isRejected(String rating) throws Exception {
        mockMvc.perform(post("/events/" + pastEvent.getId() + "/reviews").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("rating", rating))
                .andExpect(redirectedUrl("/events/" + pastEvent.getId() + "#yorumlar"))
                .andExpect(flash().attribute("reviewError", "Puan 1 ile 5 arasında olmalı."));

        assertEquals(0, reviewRepository.count());
    }

    @Test
    @DisplayName("Başka müşteri yorumu silemez, admin silebilir ve işlem kaydına yazılır")
    @Tag("F-24")
    @Tag("F-25")
    @Tag("G-04")
    void onlyAuthorOrAdmin_canDeleteReview() throws Exception {
        Review review = reviewRepository.save(new Review(userRepository.findByEmailIgnoreCase(CUSTOMER).orElseThrow(),
                pastEvent, 2, "Ses kötüydü.", LocalDateTime.now()));

        mockMvc.perform(post("/reviews/" + review.getId() + "/delete").with(csrf()).with(user(OTHER).roles("USER")))
                .andExpect(status().isForbidden());
        assertEquals(1, reviewRepository.count());

        mockMvc.perform(post("/reviews/" + review.getId() + "/delete").with(csrf()).with(user(ADMIN).roles("ADMIN")))
                .andExpect(redirectedUrl("/events/" + pastEvent.getId() + "#yorumlar"));

        assertEquals(0, reviewRepository.count());
        assertTrue(auditLogRepository.findAll().stream()
                .anyMatch(log -> log.getAction() == AuditAction.REVIEW_DELETED && log.getDetail().contains(CUSTOMER)));
    }

    @Test
    @DisplayName("Organizatör değerlendirme gönderemez")
    @Tag("F-24")
    @Tag("G-02")
    void organizer_cannotPostReview() throws Exception {
        mockMvc.perform(post("/events/" + pastEvent.getId() + "/reviews").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("rating", "5"))
                .andExpect(status().isForbidden());
    }

    private void paidTicket(Event event, User owner, String seat) {
        LocalDateTime time = event.getStartsAt().minusDays(7);
        Ticket ticket = new Ticket(event, owner, seat, time, time.plusMinutes(10));
        ticket.markPaid("EVT-" + event.getId() + seat, time);
        ticketRepository.save(ticket);
    }
}
