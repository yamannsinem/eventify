package com.eventify.integration;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
import com.eventify.follow.ArtistFollowRepository;
import com.eventify.follow.CategoryFollowRepository;
import com.eventify.follow.FavoriteRepository;
import com.eventify.follow.Notification;
import com.eventify.follow.NotificationRepository;
import com.eventify.follow.WaitlistRepository;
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
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Takip ve bildirim entegrasyon testleri")
class FollowFlowIT {

    private static final DateTimeFormatter FORM_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    private static final String ORGANIZER = "ayse@eventify.local";
    private static final String CUSTOMER = "musteri@eventify.local";
    private static final String OTHER_CUSTOMER = "ikinci@eventify.local";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private WaitlistRepository waitlistRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private ArtistFollowRepository artistFollowRepository;

    @Autowired
    private CategoryFollowRepository categoryFollowRepository;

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

    private User organizer;
    private Category konser;
    private Category tiyatro;
    private Artist griKuslar;
    private Artist kentTiyatrosu;
    private Venue arena;

    @BeforeEach
    void setUp() {
        cleanUp();
        organizer = userRepository.save(new User("Ayşe Organizatör", ORGANIZER, "hash", Role.ORGANIZER));
        userRepository.save(new User("Müşteri", CUSTOMER, "hash", Role.USER));
        userRepository.save(new User("İkinci Müşteri", OTHER_CUSTOMER, "hash", Role.USER));
        konser = categoryRepository.save(new Category("Konser", "kategori-konser.jpg"));
        tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        griKuslar = artistRepository.save(new Artist("Gri Kuşlar", null));
        kentTiyatrosu = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        arena = venueRepository.save(new Venue("Karadeniz Arena", "Trabzon", 5, 10));
    }

    @AfterEach
    void cleanUp() {
        waitlistRepository.deleteAll();
        ticketRepository.deleteAll();
        notificationRepository.deleteAll();
        favoriteRepository.deleteAll();
        artistFollowRepository.deleteAll();
        categoryFollowRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        artistRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Tükenen etkinlikte müşteri bekleme listesine girer, bilet iptal edilince bildirim alır ve listeden düşer")
    @Tag("F-23")
    @Tag("F-14")
    void soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled() throws Exception {
        Venue kulis = venueRepository.save(new Venue("Kulis Sahne", "İstanbul", 1, 2));
        Event event = eventRepository.save(new Event("Kulis Gecesi", null, konser, griKuslar, kulis, organizer,
                LocalDateTime.now().plusDays(5), 500));
        User other = userRepository.findByEmailIgnoreCase(OTHER_CUSTOMER).orElseThrow();
        Ticket first = new Ticket(event, other, "A1", LocalDateTime.now(), LocalDateTime.now());
        Ticket second = new Ticket(event, other, "A2", LocalDateTime.now(), LocalDateTime.now());
        first.markPaid("EVT-BEKLEA01", LocalDateTime.now());
        second.markPaid("EVT-BEKLEA02", LocalDateTime.now());
        ticketRepository.saveAll(List.of(first, second));

        mockMvc.perform(get("/events/" + event.getId()).with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString("id=\"waitlist-join\"")));
        mockMvc.perform(post("/follow/waitlist/" + event.getId()).with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/events/" + event.getId()))
                .andExpect(flash().attribute("info", containsString("Bekleme listesine eklendin")));
        mockMvc.perform(get("/following").with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString("waitlist-row-" + event.getId())));

        mockMvc.perform(post("/tickets/" + first.getId() + "/cancel").with(csrf()).with(user(OTHER_CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/tickets"));

        List<Notification> notifications = notificationRepository.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(CUSTOMER);
        assertEquals(1, notifications.size());
        assertTrue(notifications.get(0).getMessage().contains("Kulis Gecesi etkinliğinde koltuk açıldı"));
        assertEquals(0, waitlistRepository.count());
    }

    @Test
    @DisplayName("Bekleme listesi yalnızca müşteriye ve yalnızca tükenen etkinlikte açıktır, listeden çıkış site içine döner")
    @Tag("F-23")
    @Tag("G-02")
    void waitlist_onlyForCustomers_andOnlyWhenSoldOut() throws Exception {
        Event event = eventRepository.save(new Event("Arena Konseri", null, konser, griKuslar, arena, organizer,
                LocalDateTime.now().plusDays(5), 500));

        mockMvc.perform(post("/follow/waitlist/" + event.getId()).with(csrf()).with(user(ORGANIZER).roles("ORGANIZER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/follow/waitlist/" + event.getId()).with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/events/" + event.getId()))
                .andExpect(flash().attribute("error", "Bu etkinlikte boş koltuk var, bekleme listesine gerek yok."));
        assertEquals(0, waitlistRepository.count());

        mockMvc.perform(post("/follow/waitlist/" + event.getId() + "/remove").with(csrf()).with(user(CUSTOMER).roles("USER"))
                        .param("back", "/following"))
                .andExpect(redirectedUrl("/following"));
    }

    @Test
    @DisplayName("Sanatçıyı takip eden müşteri, yeni etkinlik açılınca bildirim alır ve açınca okundu olur")
    @Tag("F-16")
    @Tag("F-18")
    void artistFollower_getsNotificationAndOpensIt() throws Exception {
        mockMvc.perform(post("/follow/artists/" + griKuslar.getId()).with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/artists/" + griKuslar.getId()))
                .andExpect(flash().attribute("info", containsString("Gri Kuşlar takip ediliyor")));
        mockMvc.perform(post("/follow/artists/" + griKuslar.getId()).with(csrf()).with(user(CUSTOMER).roles("USER")));
        assertEquals(1, artistFollowRepository.count());

        createEvent("Trabzon Rock Gecesi", konser, griKuslar)
                .andExpect(flash().attribute("success", containsString("1 takipçiye bildirim gönderildi")));

        List<Notification> notifications = notificationRepository.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(CUSTOMER);
        assertEquals(1, notifications.size());
        Notification notification = notifications.get(0);
        assertEquals("Takip ettiğin Gri Kuşlar için yeni etkinlik: Trabzon Rock Gecesi", notification.getMessage());

        mockMvc.perform(get("/").with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString("id=\"bell-count\"")));
        mockMvc.perform(get("/notifications").with(user(CUSTOMER).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Trabzon Rock Gecesi")));

        mockMvc.perform(get("/notifications/" + notification.getId() + "/open").with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/events/" + notification.getEvent().getId()));

        assertTrue(notificationRepository.findById(notification.getId()).orElseThrow().isRead());
        mockMvc.perform(get("/").with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(not(containsString("id=\"bell-count\""))));
    }


    @Test
    @DisplayName("Müşteri bütün bildirimlerini tek seferde okundu yapar, sanatçı takibini bırakınca site içi sayfaya döner")
    @Tag("F-16")
    @Tag("F-18")
    void readAllNotifications_andUnfollowArtist() throws Exception {
        mockMvc.perform(post("/follow/artists/" + griKuslar.getId()).with(csrf()).with(user(CUSTOMER).roles("USER")));
        mockMvc.perform(post("/follow/categories/" + tiyatro.getId()).with(csrf()).with(user(CUSTOMER).roles("USER")));
        createEvent("Trabzon Rock Gecesi", konser, griKuslar);
        createEvent("Cimri", tiyatro, kentTiyatrosu);
        assertEquals(2, notificationRepository.countByRecipientEmailIgnoreCaseAndReadFalse(CUSTOMER));

        mockMvc.perform(post("/notifications/read-all").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/notifications"))
                .andExpect(flash().attribute("info", "2 bildirim okundu olarak işaretlendi."));
        assertEquals(0, notificationRepository.countByRecipientEmailIgnoreCaseAndReadFalse(CUSTOMER));

        mockMvc.perform(post("/follow/artists/" + griKuslar.getId() + "/remove").with(csrf())
                        .with(user(CUSTOMER).roles("USER")).param("back", "/following"))
                .andExpect(redirectedUrl("/following"))
                .andExpect(flash().attribute("info", "Sanatçıyı takip etmeyi bıraktın."));
        assertEquals(0, artistFollowRepository.count());
    }
    @Test
    @DisplayName("Kategori takibi bildirim getirir, takip bırakılınca yeni bildirim gelmez")
    @Tag("F-17")
    @Tag("F-18")
    void categoryFollower_stopsGettingNotificationsAfterUnfollow() throws Exception {
        mockMvc.perform(post("/follow/categories/" + tiyatro.getId()).with(csrf()).with(user(CUSTOMER).roles("USER"))
                        .param("back", "/events?category=Tiyatro"))
                .andExpect(redirectedUrl("/events?category=Tiyatro"));

        createEvent("Hamlet", tiyatro, kentTiyatrosu);
        assertEquals(1, notificationRepository.countByRecipientEmailIgnoreCaseAndReadFalse(CUSTOMER));

        mockMvc.perform(post("/follow/categories/" + tiyatro.getId() + "/remove").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/following"));
        createEvent("Martı", tiyatro, kentTiyatrosu);

        assertEquals(1, notificationRepository.countByRecipientEmailIgnoreCaseAndReadFalse(CUSTOMER));
    }

    @ParameterizedTest(name = "Dönüş adresi {0} kabul edilmez")
    @ValueSource(strings = {"//kotu.example", "https://kotu.example", "/\\kotu.example", "javascript:alert(1)",
            "/%2F%2Fkotu.example", "/%5Ckotu.example", "/\t/kotu.example"})
    @DisplayName("Dış siteye yönlendiren dönüş adresleri yok sayılır")
    @Tag("G-05")
    void unsafeBackUrl_isIgnored(String back) throws Exception {
        mockMvc.perform(post("/follow/artists/" + griKuslar.getId()).with(csrf()).with(user(CUSTOMER).roles("USER"))
                        .param("back", back))
                .andExpect(redirectedUrl("/artists/" + griKuslar.getId()));
    }

    private ResultActions createEvent(String title, Category category, Artist artist) throws Exception {
        return mockMvc.perform(post("/organizer/events").with(csrf())
                        .with(user(ORGANIZER).roles("ORGANIZER"))
                        .param("title", title)
                        .param("categoryId", category.getId().toString())
                        .param("artistId", artist.getId().toString())
                        .param("venueId", arena.getId().toString())
                        .param("startsAt", LocalDateTime.now().plusDays(10).format(FORM_DATE))
                        .param("price", "400"))
                .andExpect(redirectedUrl("/organizer/events"));
    }

    @Test
    @DisplayName("Favoriye eklenen etkinlik Favorilerim sayfasında görünür, ikinci basışta çıkar")
    @Tag("F-19")
    void favorite_toggle() throws Exception {
        Event event = savedEvent("Kuğu Gölü", konser, griKuslar, LocalDateTime.now().plusDays(4));

        mockMvc.perform(post("/favorites/" + event.getId()).with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/events/" + event.getId()))
                .andExpect(flash().attribute("info", "Etkinlik favorilerine eklendi."));
        mockMvc.perform(get("/favorites").with(user(CUSTOMER).roles("USER")))
                .andExpect(model().attribute("events", hasSize(1)))
                .andExpect(content().string(containsString("Kuğu Gölü")));
        mockMvc.perform(get("/events/" + event.getId()).with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString("Favorilerde")));

        mockMvc.perform(post("/favorites/" + event.getId()).with(csrf()).with(user(CUSTOMER).roles("USER"))
                        .param("back", "/favorites"))
                .andExpect(redirectedUrl("/favorites"))
                .andExpect(flash().attribute("info", "Etkinlik favorilerinden çıkarıldı."));
        assertEquals(0, favoriteRepository.count());
    }

    private Event savedEvent(String title, Category category, Artist artist, LocalDateTime startsAt) {
        return eventRepository.save(new Event(title, null, category, artist, arena, organizer, startsAt, 300));
    }
}
