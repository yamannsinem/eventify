package com.eventify.config;

import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.order.Coupon;
import com.eventify.order.CouponRepository;
import com.eventify.order.Payment;
import com.eventify.order.PaymentRepository;
import com.eventify.order.TicketOrder;
import com.eventify.order.TicketOrderRepository;
import com.eventify.review.Review;
import com.eventify.review.ReviewRepository;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketStatus;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Profile("!test")
@Order(4)
public class DemoOrderInitializer implements CommandLineRunner {

    private static final String DEMO_USER = "user@eventify.local";

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final TicketOrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final CouponRepository couponRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public DemoOrderInitializer(UserRepository userRepository, EventRepository eventRepository,
                                TicketRepository ticketRepository, TicketOrderRepository orderRepository,
                                PaymentRepository paymentRepository, CouponRepository couponRepository,
                                ReviewRepository reviewRepository, PasswordEncoder passwordEncoder, Clock clock) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.couponRepository = couponRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now(clock);
        coupon("HOSGELDIN10", 10, 500, today.plusDays(90), true);
        coupon("KIS25", 25, 50, today.plusDays(30), true);
        coupon("YAZ20", 20, 100, today.minusDays(10), true);
        coupon("KAPALI15", 15, 100, today.plusDays(60), false);

        User demo = userRepository.findByEmailIgnoreCase(DEMO_USER).orElse(null);
        if (demo == null || !orderRepository.findByOwnerEmailIgnoreCaseOrderByCreatedAtDescIdDesc(DEMO_USER).isEmpty()) {
            return;
        }
        User zeynep = userRepository.findByEmailIgnoreCase("zeynep@eventify.local")
                .orElseGet(() -> userRepository.save(new User("Zeynep Kaya", "zeynep@eventify.local",
                        passwordEncoder.encode(UUID.randomUUID().toString()), Role.USER)));

        eventRepository.findFirstByTitleIgnoreCase("Sonbahar Caz Akşamı").ifPresent(event -> {
            order(demo, event, List.of("C4", "C5"), null);
            order(zeynep, event, List.of("D10"), null);
            review(demo, event, 5, "Orkestra harikaydı, ses düzeni de çok iyiydi. Kesinlikle tekrar gelirim.");
            review(zeynep, event, 4, "Çok keyifli bir geceydi, sadece girişte sıra biraz uzun sürdü.");
        });
        eventRepository.findFirstByTitleIgnoreCase("Ece Tunalı: İlk Gösteri")
                .ifPresent(event -> order(demo, event, List.of("B2"), null));
        eventRepository.findFirstByTitleIgnoreCase("Deniz Aksoy Akustik")
                .ifPresent(event -> order(demo, event, List.of("D7", "D8"), couponRepository.findByCode("HOSGELDIN10").orElse(null)));
    }

    private void coupon(String code, int percent, int maxUses, LocalDate validUntil, boolean active) {
        if (couponRepository.existsByCode(code)) {
            return;
        }
        Coupon coupon = new Coupon(code, percent, maxUses, validUntil, LocalDateTime.now(clock));
        coupon.setActive(active);
        couponRepository.save(coupon);
    }

    private void order(User owner, Event event, List<String> seats, Coupon coupon) {
        Set<String> taken = ticketRepository.findByEventIdAndStatusIn(event.getId(), List.of(TicketStatus.HELD, TicketStatus.PAID))
                .stream().map(Ticket::getSeatLabel).collect(Collectors.toSet());
        if (seats.stream().anyMatch(taken::contains)) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime time = event.getStartsAt().isAfter(now) ? now.minusDays(1) : event.getStartsAt().minusDays(7);
        List<Ticket> tickets = seats.stream()
                .map(seat -> ticketRepository.save(new Ticket(event, owner, seat, time, time.plusMinutes(10))))
                .toList();
        TicketOrder order = orderRepository.save(new TicketOrder(owner, event, tickets, coupon, time));
        tickets.forEach(ticket -> ticket.markPaid(code("EVT-"), order, time));
        ticketRepository.saveAll(tickets);
        paymentRepository.save(new Payment(order, code("PAY-"), time));
        if (coupon != null) {
            coupon.use();
            couponRepository.save(coupon);
        }
    }

    private void review(User author, Event event, int rating, String comment) {
        if (!reviewRepository.existsByAuthorEmailIgnoreCaseAndEventId(author.getEmail(), event.getId())) {
            reviewRepository.save(new Review(author, event, rating, comment, event.getStartsAt().plusDays(1)));
        }
    }

    private static String code(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
