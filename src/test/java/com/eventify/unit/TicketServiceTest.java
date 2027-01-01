package com.eventify.unit;

import org.springframework.test.util.ReflectionTestUtils;
import com.eventify.ticket.SalesRow;
import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketException;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketService;
import com.eventify.ticket.TicketStatus;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("TicketService birim testleri")
class TicketServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 22, 12, 0);
    private static final String EMAIL = "musteri@eventify.local";

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    private TicketService ticketService;

    private final User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);
    private final User customer = new User("Müşteri", EMAIL, "hash", Role.USER);
    private final Event event = eventStartingAt(NOW.plusDays(3));

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        ticketService = new TicketService(ticketRepository, eventRepository, userRepository, clock);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(customer));
        when(ticketRepository.saveAllAndFlush(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @ParameterizedTest(name = "{0} koltuk seçilirse kabul edilir mi: {1}")
    @CsvSource({
            "0, false",
            "1, true",
            "4, true",
            "5, false"
    })
    @DisplayName("Koltuk sayısı sınır değerleri: en az 1, en fazla 4 koltuk")
    @Tag("F-11")
    void holdSeats_seatCountLimits(int count, boolean accepted) {
        List<String> seats = IntStream.rangeClosed(1, count).mapToObj(n -> "A" + n).toList();

        if (accepted) {
            assertEquals(count, ticketService.holdSeats(1L, seats, EMAIL).size());
        } else {
            assertThrows(TicketException.class, () -> ticketService.holdSeats(1L, seats, EMAIL));
        }
    }

    @Test
    @DisplayName("Seçilen koltuk 10 dakika boyunca ödeme bekliyor olarak ayrılır")
    @Tag("F-12")
    void holdSeats_keepsSeatForTenMinutes() {
        Ticket ticket = ticketService.holdSeats(1L, List.of("B3"), EMAIL).get(0);

        assertEquals(TicketStatus.HELD, ticket.getStatus());
        assertEquals(NOW.plusMinutes(10), ticket.getHeldUntil());
        assertEquals(300, ticket.getPrice());
    }

    @Test
    @DisplayName("Başkasının aldığı koltuk seçilemez")
    @Tag("F-11")
    @Tag("F-12")
    void holdSeats_takenSeat_isRejected() {
        User other = new User("Başka Müşteri", "baska@eventify.local", "hash", Role.USER);
        Ticket taken = new Ticket(event, other, "A1", NOW, NOW.plusMinutes(10));
        when(ticketRepository.findByEventIdAndStatusIn(eq(1L), anyCollection())).thenReturn(List.of(taken));

        TicketException error = assertThrows(TicketException.class,
                () -> ticketService.holdSeats(1L, List.of("A1"), EMAIL));

        assertTrue(error.getMessage().contains("A1"));
        verify(ticketRepository, never()).saveAllAndFlush(anyList());
    }

    @Test
    @DisplayName("Ayırma süresi dolmuşsa ödeme yapılamaz")
    @Tag("F-13")
    void pay_withoutActiveHold_isRejected() {
        assertThrows(TicketException.class, () -> ticketService.pay(1L, EMAIL));
    }

    @ParameterizedTest(name = "Etkinliğe {0} saat kala iptal edilebilir mi: {1}")
    @CsvSource({
            "25, true",
            "24, false",
            "23, false"
    })
    @DisplayName("Bilet etkinliğe 24 saatten fazla varken iptal edilebilir")
    @Tag("F-14")
    void cancel_onlyMoreThan24HoursBefore(int hoursLeft, boolean allowed) {
        Ticket ticket = new Ticket(eventStartingAt(NOW.plusHours(hoursLeft)), customer, "A1", NOW.minusDays(1), NOW);
        ticket.markPaid("EVT-TEST0001", NOW.minusDays(1));
        when(ticketRepository.findById(7L)).thenReturn(Optional.of(ticket));

        if (allowed) {
            ticketService.cancel(7L, EMAIL);
            assertEquals(TicketStatus.CANCELLED, ticket.getStatus());
        } else {
            assertThrows(TicketException.class, () -> ticketService.cancel(7L, EMAIL));
            assertEquals(TicketStatus.PAID, ticket.getStatus());
        }
    }

    @Test
    @DisplayName("Satış raporu organizatöre yalnızca kendi etkinliklerinin satılan bilet, doluluk ve gelirini gösterir")
    @Tag("F-15")
    void salesReport_organizerSeesOnlyOwnEvents() {
        ReflectionTestUtils.setField(event, "id", 1L);
        Ticket first = new Ticket(event, customer, "A1", NOW, NOW.plusMinutes(10));
        Ticket second = new Ticket(event, customer, "A2", NOW, NOW.plusMinutes(10));
        first.markPaid("EVT-RAPOR001", NOW);
        second.markPaid("EVT-RAPOR002", NOW);
        when(eventRepository.findByOrganizerEmailIgnoreCaseOrderByStartsAtAsc("org@eventify.local")).thenReturn(List.of(event));
        when(ticketRepository.findByEventIdAndStatus(1L, TicketStatus.PAID)).thenReturn(List.of(first, second));

        List<SalesRow> rows = ticketService.salesReport("org@eventify.local", false);

        assertEquals(1, rows.size());
        assertEquals(2, rows.get(0).sold());
        assertEquals(50, rows.get(0).capacity());
        assertEquals(600, rows.get(0).revenue());
        verify(eventRepository, never()).findAllByOrderByStartsAtAsc();
    }

    private Event eventStartingAt(LocalDateTime startsAt) {
        return new Event("Hamlet", null, new Category("Tiyatro", "kategori-tiyatro.jpg"), new Artist("Kent Tiyatrosu", null),
                new Venue("Gar Sahnesi", "Ankara", 5, 10), organizer, startsAt, 300);
    }
}
