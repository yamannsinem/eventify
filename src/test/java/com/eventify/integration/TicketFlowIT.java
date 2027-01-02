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
import com.eventify.ticket.TicketException;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketService;
import com.eventify.ticket.TicketStatus;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
@DisplayName("Bilet ve rezervasyon entegrasyon testleri")
class TicketFlowIT {

    private static final String CUSTOMER = "musteri@eventify.local";
    private static final String SECOND_CUSTOMER = "ikinci@eventify.local";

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

    @Autowired
    private TicketService ticketService;

    private User customer;
    private Event event;

    @BeforeEach
    void setUp() {
        cleanUp();
        User organizer = userRepository.save(new User("Ayşe Organizatör", "ayse@eventify.local", "hash", Role.ORGANIZER));
        customer = userRepository.save(new User("Müşteri", CUSTOMER, "hash", Role.USER));
        userRepository.save(new User("İkinci Müşteri", SECOND_CUSTOMER, "hash", Role.USER));
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 5, 10));
        event = eventRepository.save(new Event("Hamlet", null, tiyatro, kent, gar, organizer,
                LocalDateTime.now().plusDays(5), 300));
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
    @DisplayName("Müşteri iki koltuk ayırır, öder ve biletleri Biletlerim sayfasında görür")
    @Tag("F-11")
    @Tag("F-13")
    void customer_holdsAndPaysSeats() throws Exception {
        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("seats", "A1", "A2"))
                .andExpect(redirectedUrl("/checkout/" + event.getId()));

        mockMvc.perform(get("/checkout/" + event.getId()).with(user(CUSTOMER).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("₺600")));

        mockMvc.perform(post("/checkout/" + event.getId() + "/pay").with(csrf())
                        .with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/tickets"));

        List<Ticket> tickets = ticketRepository.findByEventIdAndStatus(event.getId(), TicketStatus.PAID);
        assertEquals(2, tickets.size());
        assertNotNull(tickets.get(0).getCode());

        mockMvc.perform(get("/tickets").with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString(tickets.get(0).getCode())));
    }

    @Test
    @DisplayName("Fiyat kategorili etkinlikte ödeme tutarı koltukların sıra fiyatlarının toplamıdır")
    @Tag("F-11")
    @Tag("F-13")
    void zonePrices_areChargedPerSeat() throws Exception {
        event.setZonePrices(900, 600);
        eventRepository.save(event);

        mockMvc.perform(get("/events/" + event.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("1. kategori")))
                .andExpect(content().string(containsString("₺900")));

        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("seats", "A1", "E10"))
                .andExpect(redirectedUrl("/checkout/" + event.getId()));

        mockMvc.perform(get("/checkout/" + event.getId()).with(user(CUSTOMER).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("₺1200")));
    }

    @Test
    @DisplayName("Aynı koltuk iki farklı müşteriye satılamaz")
    @Tag("F-12")
    void sameSeat_cannotBeTakenTwice() throws Exception {
        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("seats", "A1"))
                .andExpect(redirectedUrl("/checkout/" + event.getId()));

        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user(SECOND_CUSTOMER).roles("USER"))
                        .param("seats", "A1"))
                .andExpect(redirectedUrl("/events/" + event.getId() + "#koltuklar"))
                .andExpect(flash().attribute("error", containsString("A1")));

        assertEquals(1, ticketRepository.count());
    }

    @Test
    @DisplayName("Süresi dolan ayırma koltuğu serbest bırakır, başka müşteri alabilir")
    @Tag("F-12")
    void expiredHold_releasesSeat() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        ticketRepository.save(new Ticket(event, customer, "A1", now.minusMinutes(11), now.minusMinutes(1)));

        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user(SECOND_CUSTOMER).roles("USER"))
                        .param("seats", "A1"))
                .andExpect(redirectedUrl("/checkout/" + event.getId()));

        List<Ticket> held = ticketRepository.findByEventIdAndStatus(event.getId(), TicketStatus.HELD);
        assertEquals(1, held.size());
        assertEquals(SECOND_CUSTOMER, held.get(0).getOwner().getEmail());
    }

    @Test
    @DisplayName("Organizatör bilet alamaz (403)")
    @Tag("F-11")
    @Tag("G-02")
    void organizer_cannotHoldSeats() throws Exception {
        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user("ayse@eventify.local").roles("ORGANIZER"))
                        .param("seats", "A1"))
                .andExpect(status().isForbidden());

        assertEquals(0, ticketRepository.count());
    }

    @Test
    @DisplayName("Satış raporu satılan bilet sayısını ve geliri gösterir")
    @Tag("F-15")
    void salesReport_showsSoldTicketsAndRevenue() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        for (String seat : List.of("B1", "B2")) {
            Ticket ticket = new Ticket(event, customer, seat, now, now.plusMinutes(10));
            ticket.markPaid("EVT-RAPOR-" + seat, now);
            ticketRepository.save(ticket);
        }

        mockMvc.perform(get("/organizer/sales").with(user("ayse@eventify.local").roles("ORGANIZER")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalSold", 2))
                .andExpect(model().attribute("totalRevenue", 600));
    }

    @Test
    @DisplayName("Müşteri kendi biletini iptal eder, başka müşteri aynı bileti iptal edemez")
    @Tag("F-14")
    @Tag("G-04")
    void cancel_ownTicketOnly() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        Ticket ticket = new Ticket(event, customer, "C3", now, now.plusMinutes(10));
        ticket.markPaid("EVT-IPTAL-C3", now);
        Long id = ticketRepository.save(ticket).getId();

        mockMvc.perform(post("/tickets/" + id + "/cancel").with(csrf()).with(user(SECOND_CUSTOMER).roles("USER")))
                .andExpect(status().isForbidden());
        assertEquals(TicketStatus.PAID, ticketRepository.findById(id).orElseThrow().getStatus());

        mockMvc.perform(post("/tickets/" + id + "/cancel").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/tickets"))
                .andExpect(flash().attribute("success", containsString("EVT-IPTAL-C3")));
        assertEquals(TicketStatus.CANCELLED, ticketRepository.findById(id).orElseThrow().getStatus());
    }

    @Test
    @DisplayName("Ayrılmış koltuk yokken ödeme sayfası ve ödeme etkinliğe geri döner, koltuk seçimi iptal edilince ayırma kalkar")
    @Tag("F-12")
    @Tag("F-13")
    void checkoutWithoutHold_returnsToEvent_andReleaseDropsHold() throws Exception {
        mockMvc.perform(get("/checkout/" + event.getId()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/events/" + event.getId()))
                .andExpect(flash().attribute("error", "Koltuk ayırma süren doldu, koltukları yeniden seçmelisin."));
        mockMvc.perform(post("/checkout/" + event.getId() + "/pay").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/events/" + event.getId()))
                .andExpect(flash().attributeExists("error"));

        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("seats", "C3"))
                .andExpect(redirectedUrl("/checkout/" + event.getId()));
        assertEquals(1, ticketRepository.findByEventIdAndStatus(event.getId(), TicketStatus.HELD).size());

        mockMvc.perform(post("/checkout/" + event.getId() + "/release").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/events/" + event.getId()))
                .andExpect(flash().attribute("info", "Koltuk seçimin iptal edildi."));
        assertEquals(0, ticketRepository.findByEventIdAndStatus(event.getId(), TicketStatus.HELD).size());
    }

    @ParameterizedTest(name = "{0} koltuğu seçilince hata: {1}")
    @CsvSource({
            "F1, F1 numaralı koltuk bu salonda yok.",
            "A11, A11 numaralı koltuk bu salonda yok.",
            "A0, A0 numaralı koltuk bu salonda yok.",
            "Z, Z numaralı koltuk bu salonda yok."
    })
    @DisplayName("Salonda olmayan koltuk seçilemez, müşteri etkinlik sayfasına hata mesajıyla döner")
    @Tag("F-11")
    void seatOutsideVenue_isRejected(String seat, String message) throws Exception {
        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("seats", seat))
                .andExpect(redirectedUrl("/events/" + event.getId() + "#koltuklar"))
                .andExpect(flash().attribute("error", message));
        assertEquals(0, ticketRepository.count());
    }

    @Test
    @DisplayName("Aynı koltuğa aynı anda basan 10 müşteriden yalnızca biri koltuğu alır, diğerleri hata mesajı görür")
    @Tag("F-12")
    void sameSeat_tenCustomersAtOnce_onlyOneGetsIt() throws Exception {
        int customers = 10;
        for (int i = 0; i < customers; i++) {
            userRepository.save(new User("Yarışan Müşteri " + i, "yarisan" + i + "@eventify.local", "hash", Role.USER));
        }
        ExecutorService pool = Executors.newFixedThreadPool(customers);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < customers; i++) {
            String email = "yarisan" + i + "@eventify.local";
            results.add(pool.submit(() -> {
                start.await();
                try {
                    ticketService.holdSeats(event.getId(), List.of("C5"), email);
                    return true;
                } catch (TicketException e) {
                    return false;
                }
            }));
        }
        start.countDown();
        int winners = 0;
        for (Future<Boolean> result : results) {
            if (result.get(30, TimeUnit.SECONDS)) {
                winners++;
            }
        }
        pool.shutdown();

        assertEquals(1, winners);
        assertEquals(1, ticketRepository.findByEventIdAndStatus(event.getId(), TicketStatus.HELD).size());
    }
}
