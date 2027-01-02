package com.eventify.ai.generated;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.NotFoundException;
import com.eventify.event.Venue;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketService;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@Tag("AI")
@DisplayName("AI kapsam testi: TicketService")
class TicketServiceAiTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-22T09:00:00Z"), ZoneId.of("Europe/Istanbul"));
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketService = new TicketService(ticketRepository, eventRepository, userRepository, clock, eventPublisher);
    }

    @Test
    @DisplayName("Var olmayan etkinlik için koltuk ayrılmaya çalışıldığında NotFoundException fırlatılır")
    @Tag("F-12")
    void holdSeats_eventNotFound_throwsNotFoundException() {
        Long eventId = 999L;
        List<String> seats = List.of("A1");
        String email = "test@eventify.local";
        when(eventRepository.findById(eventId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> ticketService.holdSeats(eventId, seats, email)
        );

        assertEquals("Etkinlik bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Var olmayan kullanıcı için koltuk ayrılmaya çalışıldığında NotFoundException fırlatılır")
    @Tag("F-12")
    void holdSeats_userNotFound_throwsNotFoundException() {
        Long eventId = 1L;
        List<String> seats = List.of("A1");
        String email = "bilinmeyen@eventify.local";

        Venue venue = new Venue("Salon A", "İstanbul", 10, 20);
        Category category = new Category("Müzik", "muzik.jpg");
        Artist artist = new Artist("Sanatçı", "Biyografi");
        User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);
        Event event = new Event("Konser", "Açıklama", category, artist, venue, organizer, LocalDateTime.now(clock).plusDays(2), 100);

        when(eventRepository.findById(eventId)).thenReturn(Optional.of(event));
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> ticketService.holdSeats(eventId, seats, email)
        );

        assertEquals("Kullanıcı bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Var olmayan bilet iptal edilmeye çalışıldığında NotFoundException fırlatılır")
    @Tag("F-14")
    void cancel_ticketNotFound_throwsNotFoundException() {
        Long ticketId = 999L;
        String email = "test@eventify.local";
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> ticketService.cancel(ticketId, email)
        );

        assertEquals("Bilet bulunamadı", exception.getMessage());
    }
}
