package com.eventify.integration;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Etkinlik modülü entegrasyon testleri")
class EventFlowIT {

    private static final DateTimeFormatter FORM_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Autowired
    private MockMvc mockMvc;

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

    private Category tiyatro;
    private Artist kent;
    private Venue gar;
    private Event hamlet;

    @BeforeEach
    void setUp() {
        cleanUp();
        User organizer = userRepository.save(new User("Ayşe Organizatör", "ayse@eventify.local", "hash", Role.ORGANIZER));
        tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 8, 16));
        hamlet = eventRepository.save(new Event("Hamlet", "Klasik bir oyun.", tiyatro, kent, gar, organizer,
                LocalDateTime.now().plusDays(5), 320));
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
    @DisplayName("Ziyaretçi etkinlik arar ve detay sayfasını açar, olmayan etkinlikte 404 alır")
    @Tag("F-06")
    @Tag("F-07")
    void visitor_searchesAndOpensEvent() throws Exception {
        mockMvc.perform(get("/events").param("q", "hamlet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hamlet")));

        mockMvc.perform(get("/events/" + hamlet.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Gar Sahnesi")));

        mockMvc.perform(get("/events/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Şehir listesi etkinlik sayısıyla gelir, tarih aralığı ve gelecek ay filtresi doğru etkinlikleri gösterir")
    @Tag("F-06")
    void visitor_filtersByCityAndDateRange() throws Exception {
        LocalDate day = hamlet.getStartsAt().toLocalDate();

        mockMvc.perform(get("/events"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ankara (1)")));

        mockMvc.perform(get("/events").param("city", "Ankara").param("when", "range")
                        .param("from", day.minusDays(1).toString()).param("to", day.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("event-link-" + hamlet.getId())));

        mockMvc.perform(get("/events").param("when", "range").param("from", day.plusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("event-link-" + hamlet.getId()))));
    }

    @Test
    @DisplayName("Mekan şehri 81 il listesinden seçilmeli, listede olmayan şehir kaydedilmez")
    @Tag("F-09")
    void organizer_venueCity_mustBeAProvince() throws Exception {
        mockMvc.perform(post("/organizer/venues").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("name", "Yeni Sahne").param("city", "Atlantis")
                        .param("rowCount", "5").param("seatsPerRow", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Listeden bir il seçin")));
        assertEquals(1, venueRepository.count());

        mockMvc.perform(post("/organizer/venues").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("name", "Yeni Sahne").param("city", "Eskişehir")
                        .param("rowCount", "5").param("seatsPerRow", "10"))
                .andExpect(redirectedUrl("/organizer/venues"));
        assertEquals(2, venueRepository.count());
    }

    @Test
    @DisplayName("Başka organizatörün etkinliği düzenlenemez ve silinemez (403), admin silebilir")
    @Tag("F-08")
    @Tag("G-04")
    void otherOrganizer_isForbidden_adminCanDelete() throws Exception {
        mockMvc.perform(get("/organizer/events/" + hamlet.getId() + "/edit")
                        .with(user("mehmet@eventify.local").roles("ORGANIZER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/organizer/events/" + hamlet.getId() + "/delete").with(csrf())
                        .with(user("mehmet@eventify.local").roles("ORGANIZER")))
                .andExpect(status().isForbidden());
        assertEquals(1, eventRepository.count());

        mockMvc.perform(post("/admin/events/" + hamlet.getId() + "/delete").with(csrf())
                        .with(user("admin@eventify.local").roles("ADMIN")))
                .andExpect(redirectedUrl("/admin/events"));
        assertEquals(0, eventRepository.count());
    }

    @Test
    @DisplayName("REST API etkinlikleri JSON olarak döner, olmayan etkinlikte 404 verir")
    @Tag("F-10")
    void api_returnsEventsAsJson() throws Exception {
        mockMvc.perform(get("/api/events").param("city", "Ankara"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Hamlet"))
                .andExpect(jsonPath("$[0].venue").value("Gar Sahnesi"))
                .andExpect(jsonPath("$[0].capacity").value(128));

        mockMvc.perform(get("/api/events/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Hatalı etkinlik formu hatalarıyla geri döner, bileti satılmış etkinliği ne organizatör ne admin silebilir")
    @Tag("F-08")
    void eventForm_errors_andEventWithTicketsCannotBeDeleted() throws Exception {
        mockMvc.perform(post("/organizer/events").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("title", "").param("price", "-1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Etkinlik adı boş bırakılamaz")))
                .andExpect(content().string(containsString("Fiyat negatif olamaz")));

        mockMvc.perform(post("/organizer/events/" + hamlet.getId()).with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("title", " ").param("price", "320"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Etkinlik adı boş bırakılamaz")));
        assertEquals("Hamlet", eventRepository.findById(hamlet.getId()).orElseThrow().getTitle());

        User customer = userRepository.save(new User("Müşteri", "musteri@eventify.local", "hash", Role.USER));
        Ticket ticket = new Ticket(hamlet, customer, "A1", LocalDateTime.now(), LocalDateTime.now());
        ticket.markPaid("EVT-SILME01", LocalDateTime.now());
        ticketRepository.save(ticket);

        mockMvc.perform(post("/organizer/events/" + hamlet.getId() + "/delete").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER")))
                .andExpect(redirectedUrl("/organizer/events"))
                .andExpect(flash().attributeExists("error"));
        mockMvc.perform(post("/admin/events/" + hamlet.getId() + "/delete").with(csrf())
                        .with(user("admin@eventify.local").roles("ADMIN")))
                .andExpect(redirectedUrl("/admin/events"))
                .andExpect(flash().attributeExists("error"));
        assertEquals(1, eventRepository.count());

        ticketRepository.deleteAll();
        mockMvc.perform(post("/organizer/events/" + hamlet.getId() + "/delete").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER")))
                .andExpect(flash().attribute("success", "Etkinlik silindi."));
        assertEquals(0, eventRepository.count());
    }

    @Test
    @DisplayName("Kategori adı tekrar edemez, içinde etkinlik olan kategori silinemez, boş kategori silinir")
    @Tag("F-09")
    void admin_categories_uniqueName_andInUseCannotBeDeleted() throws Exception {
        mockMvc.perform(post("/admin/categories").with(csrf()).with(user("admin@eventify.local").roles("ADMIN"))
                        .param("name", "").param("imageName", "kategori-dans.jpg"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kategori adı boş bırakılamaz")));

        mockMvc.perform(post("/admin/categories").with(csrf()).with(user("admin@eventify.local").roles("ADMIN"))
                        .param("name", " tiyatro ").param("imageName", "kategori-tiyatro.jpg"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bu isimde bir kategori zaten var")));

        mockMvc.perform(post("/admin/categories").with(csrf()).with(user("admin@eventify.local").roles("ADMIN"))
                        .param("name", "Dans").param("imageName", "bilinmeyen.jpg"))
                .andExpect(redirectedUrl("/admin/categories"))
                .andExpect(flash().attribute("success", "Dans kategorisi eklendi."));
        Category dans = categoryRepository.findFirstByNameIgnoreCase("Dans").orElseThrow();
        assertEquals("panel-isiklar.jpg", dans.getImageName());

        mockMvc.perform(post("/admin/categories/" + tiyatro.getId() + "/delete").with(csrf())
                        .with(user("admin@eventify.local").roles("ADMIN")))
                .andExpect(flash().attributeExists("error"));
        mockMvc.perform(post("/admin/categories/" + dans.getId() + "/delete").with(csrf())
                        .with(user("admin@eventify.local").roles("ADMIN")))
                .andExpect(flash().attribute("success", "Kategori silindi."));
        assertEquals(1, categoryRepository.count());
    }

    @Test
    @DisplayName("Aynı isimde ikinci sanatçı eklenemez, boş ad kabul edilmez")
    @Tag("F-09")
    void organizer_artistName_mustBeUnique() throws Exception {
        mockMvc.perform(post("/organizer/artists").with(csrf()).with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("name", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sanatçı adı boş bırakılamaz")));

        mockMvc.perform(post("/organizer/artists").with(csrf()).with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("name", "KENT TİYATROSU"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bu isimde bir sanatçı zaten var")));
        assertEquals(1, artistRepository.count());
    }

    @Test
    @DisplayName("REST API tek etkinliği fiyat kategorileriyle birlikte JSON olarak döner")
    @Tag("F-10")
    void api_detail_returnsSingleEventWithPriceZones() throws Exception {
        hamlet.setZonePrices(750, 500);
        eventRepository.save(hamlet);

        mockMvc.perform(get("/api/events/" + hamlet.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Hamlet"))
                .andExpect(jsonPath("$.city").value("Ankara"))
                .andExpect(jsonPath("$.frontPrice").value(750))
                .andExpect(jsonPath("$.middlePrice").value(500))
                .andExpect(jsonPath("$.price").value(320));
    }

    @Test
    @DisplayName("12'den fazla sonuçta liste sayfalara bölünür, sonraki sayfa linki filtreleri korur")
    @Tag("F-06")
    void visitor_pagesThroughResults_keepingFilters() throws Exception {
        User organizer = userRepository.findByEmailIgnoreCase("ayse@eventify.local").orElseThrow();
        for (int i = 1; i <= 12; i++) {
            eventRepository.save(new Event("Ankara Gecesi " + i, null, tiyatro, kent, gar, organizer,
                    LocalDateTime.now().plusDays(10 + i), 200));
        }

        mockMvc.perform(get("/events").param("city", "Ankara"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"page-info\">1 / 2<")))
                .andExpect(content().string(containsString("/events?city=Ankara&amp;page=1")))
                .andExpect(content().string(not(containsString("id=\"page-prev\""))));

        mockMvc.perform(get("/events").param("city", "Ankara").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(">13<")))
                .andExpect(content().string(containsString("Ankara Gecesi 12")))
                .andExpect(content().string(not(containsString("Ankara Gecesi 11"))))
                .andExpect(content().string(containsString("id=\"page-prev\"")));
    }
}
