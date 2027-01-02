package com.eventify.unit;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.follow.Notification;
import com.eventify.follow.NotificationRepository;
import com.eventify.follow.WaitlistEntry;
import com.eventify.follow.WaitlistException;
import com.eventify.follow.WaitlistRepository;
import com.eventify.follow.WaitlistService;
import com.eventify.ticket.SeatReleasedEvent;
import com.eventify.ticket.TicketService;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("WaitlistService birim testleri")
class WaitlistServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 2, 12, 0);
    private static final String EMAIL = "deniz@mail.com";

    @Mock
    private WaitlistRepository waitlistRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private TicketService ticketService;

    private WaitlistService service;
    private User deniz;
    private Event event;

    @BeforeEach
    void setUp() {
        service = new WaitlistService(waitlistRepository, eventRepository, userRepository, notificationRepository,
                ticketService, Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL));
        deniz = new User("Deniz Kaya", EMAIL, "hash", Role.USER);
        User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);
        event = new Event("Kulis Gecesi", null, new Category("Stand-up", "kategori-standup.jpg"),
                new Artist("Hasan Can Kaya", null), new Venue("Kulis Sahne", "İstanbul", 1, 2), organizer,
                NOW.plusDays(5), 1200);
        ReflectionTestUtils.setField(event, "id", 9L);
        when(eventRepository.findById(9L)).thenReturn(Optional.of(event));
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(deniz));
        when(waitlistRepository.save(any(WaitlistEntry.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("Boş koltuk varken listeye girilemez; tükenince girilir, ikinci kez girmek yeni kayıt açmaz")
    @Tag("F-23")
    void join_onlyWhenSoldOut_andOnlyOnce() {
        when(ticketService.takenSeats(9L)).thenReturn(Set.of("A1"));
        assertEquals("Bu etkinlikte boş koltuk var, bekleme listesine gerek yok.",
                assertThrows(WaitlistException.class, () -> service.join(9L, EMAIL)).getMessage());

        when(ticketService.takenSeats(9L)).thenReturn(Set.of("A1", "A2"));
        WaitlistEntry entry = service.join(9L, EMAIL);
        assertSame(deniz, entry.getUser());
        assertEquals(NOW, entry.getCreatedAt());

        when(waitlistRepository.findByUserEmailIgnoreCaseAndEventId(EMAIL, 9L)).thenReturn(Optional.of(entry));
        assertSame(entry, service.join(9L, EMAIL));
        verify(waitlistRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Başlamış etkinliğin bekleme listesine girilemez")
    @Tag("F-23")
    void join_afterEventStarted_isRejected() {
        event.setStartsAt(NOW.minusMinutes(1));
        when(ticketService.takenSeats(9L)).thenReturn(Set.of("A1", "A2"));

        assertThrows(WaitlistException.class, () -> service.join(9L, EMAIL));
        verify(waitlistRepository, never()).save(any());
    }

    @Test
    @DisplayName("Koltuk açılınca listedeki herkese bildirim gider ve liste temizlenir")
    @Tag("F-23")
    @SuppressWarnings("unchecked")
    void seatReleased_notifiesEveryoneOnList_andClearsIt() {
        User ali = new User("Ali Demir", "ali@mail.com", "hash", Role.USER);
        List<WaitlistEntry> entries = List.of(new WaitlistEntry(deniz, event, NOW.minusDays(1)),
                new WaitlistEntry(ali, event, NOW.minusHours(2)));
        when(waitlistRepository.findByEventIdOrderByCreatedAtAsc(9L)).thenReturn(entries);
        ArgumentCaptor<List<Notification>> saved = ArgumentCaptor.forClass(List.class);

        int notified = service.onSeatReleased(new SeatReleasedEvent(9L));

        assertEquals(2, notified);
        verify(notificationRepository).saveAll(saved.capture());
        assertEquals(List.of(deniz, ali), saved.getValue().stream().map(Notification::getRecipient).toList());
        assertTrue(saved.getValue().get(0).getMessage().contains("Kulis Gecesi etkinliğinde koltuk açıldı"));
        verify(waitlistRepository).deleteAll(entries);
        assertEquals(0, service.onSeatReleased(new SeatReleasedEvent(10L)));
    }

    @Test
    @DisplayName("Listeden çıkan müşterinin kaydı silinir, listede olmayan için işlem yapılmaz")
    @Tag("F-23")
    void leave_removesOwnEntryOnly() {
        WaitlistEntry entry = new WaitlistEntry(deniz, event, NOW);
        when(waitlistRepository.findByUserEmailIgnoreCaseAndEventId(EMAIL, 9L)).thenReturn(Optional.of(entry));

        service.leave(9L, EMAIL);
        service.leave(9L, "baska@mail.com");

        verify(waitlistRepository, times(1)).delete(entry);
        assertTrue(service.isWaiting(9L, EMAIL));
    }
}
