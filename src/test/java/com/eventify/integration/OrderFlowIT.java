package com.eventify.integration;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
import com.eventify.order.Coupon;
import com.eventify.order.CouponRepository;
import com.eventify.order.Payment;
import com.eventify.order.PaymentRepository;
import com.eventify.order.PaymentStatus;
import com.eventify.order.TicketOrderRepository;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketStatus;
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
import java.util.List;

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
@DisplayName("Sipariş, ödeme ve kupon entegrasyon testleri")
class OrderFlowIT {

    private static final String CUSTOMER = "musteri@eventify.local";
    private static final String SECOND_CUSTOMER = "ikinci@eventify.local";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TicketOrderRepository orderRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private CouponRepository couponRepository;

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

    private Event event;

    @BeforeEach
    void setUp() {
        cleanUp();
        User organizer = userRepository.save(new User("Ayşe Organizatör", "ayse@eventify.local", "hash", Role.ORGANIZER));
        userRepository.save(new User("Müşteri", CUSTOMER, "hash", Role.USER));
        userRepository.save(new User("İkinci Müşteri", SECOND_CUSTOMER, "hash", Role.USER));
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 5, 10));
        event = eventRepository.save(new Event("Hamlet", null, tiyatro, kent, gar, organizer,
                LocalDateTime.now().plusDays(5), 300));
        couponRepository.save(new Coupon("KIS25", 25, 10, LocalDate.now().plusDays(10), LocalDateTime.now()));
    }

    @AfterEach
    void cleanUp() {
        ticketRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        artistRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
        couponRepository.deleteAll();
    }

    @Test
    @DisplayName("Müşteri kuponla öder, indirimli sipariş ve ödeme kaydı oluşur, Siparişlerim sayfasında görünür")
    @Tag("F-22")
    @Tag("F-23")
    void customer_paysWithCoupon() throws Exception {
        hold(CUSTOMER, "A1", "A2");

        mockMvc.perform(post("/checkout/" + event.getId() + "/pay").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("couponCode", " kis25 "))
                .andExpect(redirectedUrl("/tickets"))
                .andExpect(flash().attribute("success", containsString("₺150 indirim")));

        assertEquals(1, orderRepository.count());
        Payment payment = paymentRepository.findAll().get(0);
        assertEquals(450, payment.getAmount());
        assertEquals(PaymentStatus.COMPLETED, payment.getStatus());
        assertEquals(1, couponRepository.findByCode("KIS25").orElseThrow().getUsedCount());

        mockMvc.perform(get("/orders").with(user(CUSTOMER).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("₺450")))
                .andExpect(content().string(containsString("KIS25")))
                .andExpect(content().string(containsString(payment.getReference())));
    }

    @Test
    @DisplayName("Geçersiz kuponla ödeme yapılmaz, ödeme sayfasına hata ile dönülür ve koltuklar ayrılmış kalır")
    @Tag("F-22")
    void invalidCoupon_keepsHoldAndShowsError() throws Exception {
        hold(CUSTOMER, "B1");

        mockMvc.perform(post("/checkout/" + event.getId() + "/pay").with(csrf())
                        .with(user(CUSTOMER).roles("USER"))
                        .param("couponCode", "YOKBOYLE"))
                .andExpect(redirectedUrl("/checkout/" + event.getId()))
                .andExpect(flash().attribute("error", "Kupon kodu geçersiz."));

        assertEquals(0, orderRepository.count());
        assertEquals(TicketStatus.HELD, ticketRepository.findAll().get(0).getStatus());
    }

    @Test
    @DisplayName("İki biletten biri iptal edilince ödeme kısmi iade olur, ikincisi de iptal edilince iade edildi olur")
    @Tag("F-14")
    @Tag("F-23")
    void cancellingTickets_refundsPayment() throws Exception {
        hold(CUSTOMER, "C1", "C2");
        mockMvc.perform(post("/checkout/" + event.getId() + "/pay").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/tickets"));
        List<Ticket> tickets = ticketRepository.findByEventIdAndStatus(event.getId(), TicketStatus.PAID);

        mockMvc.perform(post("/tickets/" + tickets.get(0).getId() + "/cancel").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/tickets"))
                .andExpect(flash().attribute("success", containsString("₺300 iade")));

        Payment payment = paymentRepository.findAll().get(0);
        assertEquals(PaymentStatus.PARTIALLY_REFUNDED, payment.getStatus());
        assertEquals(300, payment.getRefundedAmount());

        mockMvc.perform(post("/tickets/" + tickets.get(1).getId() + "/cancel").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/tickets"));

        payment = paymentRepository.findAll().get(0);
        assertEquals(PaymentStatus.REFUNDED, payment.getStatus());
        assertEquals(600, payment.getRefundedAmount());

        mockMvc.perform(get("/orders").with(user(CUSTOMER).roles("USER")))
                .andExpect(content().string(containsString("İade edildi")));
    }

    @Test
    @DisplayName("Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür")
    @Tag("F-23")
    @Tag("G-04")
    void ordersPage_showsOnlyOwnOrders() throws Exception {
        hold(CUSTOMER, "D1");
        mockMvc.perform(post("/checkout/" + event.getId() + "/pay").with(csrf()).with(user(CUSTOMER).roles("USER")))
                .andExpect(redirectedUrl("/tickets"));
        String reference = paymentRepository.findAll().get(0).getReference();

        mockMvc.perform(get("/orders").with(user(SECOND_CUSTOMER).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(reference))))
                .andExpect(content().string(containsString("Henüz siparişin yok")));
    }

    @Test
    @DisplayName("Ödeme sayfasında kupon alanı ve geçersiz kupon hatası görünür")
    @Tag("F-22")
    void checkoutPage_showsCouponFieldAndError() throws Exception {
        hold(CUSTOMER, "E1");

        mockMvc.perform(get("/checkout/" + event.getId()).with(user(CUSTOMER).roles("USER"))
                        .flashAttr("error", "Kuponun süresi dolmuş."))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"coupon-code\"")))
                .andExpect(content().string(containsString("Kuponun süresi dolmuş.")));
        assertTrue(couponRepository.existsByCode("KIS25"));
    }

    private void hold(String email, String... seats) throws Exception {
        mockMvc.perform(post("/events/" + event.getId() + "/hold").with(csrf())
                        .with(user(email).roles("USER"))
                        .param("seats", seats))
                .andExpect(redirectedUrl("/checkout/" + event.getId()));
    }
}
