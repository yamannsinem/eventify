package com.eventify.integration;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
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
    @DisplayName("Organizatör yeni etkinlik oluşturur, etkinlik kendi adına kaydedilir")
    @Tag("F-08")
    void organizer_createsEvent() throws Exception {
        mockMvc.perform(post("/organizer/events").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("title", "Martı")
                        .param("categoryId", tiyatro.getId().toString())
                        .param("artistId", kent.getId().toString())
                        .param("venueId", gar.getId().toString())
                        .param("startsAt", LocalDateTime.now().plusDays(10).format(FORM_DATE))
                        .param("price", "280"))
                .andExpect(redirectedUrl("/organizer/events"));

        assertEquals(2, eventRepository.count());
        Event created = eventRepository.findByOrganizerEmailIgnoreCaseOrderByStartsAtAsc("ayse@eventify.local").get(1);
        assertEquals("Martı", created.getTitle());
    }

    @Test
    @DisplayName("Geçmiş tarihli etkinlik oluşturulamaz, formda hata gösterilir")
    @Tag("F-08")
    void pastDate_isRejected() throws Exception {
        mockMvc.perform(post("/organizer/events").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("title", "Geçmiş Etkinlik")
                        .param("categoryId", tiyatro.getId().toString())
                        .param("artistId", kent.getId().toString())
                        .param("venueId", gar.getId().toString())
                        .param("startsAt", LocalDateTime.now().minusDays(1).format(FORM_DATE))
                        .param("price", "100"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "startsAt"));

        assertEquals(1, eventRepository.count());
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
}
