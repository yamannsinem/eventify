package com.eventify.unit;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventAccessDeniedException;
import com.eventify.event.EventForm;
import com.eventify.event.EventHasTicketsException;
import com.eventify.event.EventRepository;
import com.eventify.event.EventSearch;
import com.eventify.event.EventService;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
import com.eventify.ticket.TicketRepository;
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

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("EventService birim testleri")
class EventServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 22, 12, 0);

    @Mock
    private EventRepository eventRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private VenueRepository venueRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private AuditService auditService;

    private EventService eventService;

    private final User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        eventService = new EventService(eventRepository, categoryRepository, artistRepository,
                venueRepository, userRepository, ticketRepository, auditService, clock);
    }

    @Test
    @DisplayName("Arama metni etkinlik adı, sanatçı, mekan, şehir veya kategoride büyük-küçük harf fark etmeden aranır")
    @Tag("F-06")
    void search_matchesTitleArtistOrVenue_ignoringCase() {
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW)).thenReturn(List.of(
                event("Gece Yarısı Caz", "Caz Orkestrası", "Liman Sahnesi", NOW.plusDays(2), 450),
                event("Hamlet", "Kent Tiyatrosu", "Gar Sahnesi", NOW.plusDays(4), 320)));

        assertEquals("Hamlet", eventService.search(new EventSearch("KENT", null, null, null, false)).get(0).getTitle());
        assertEquals("Hamlet", eventService.search(new EventSearch("gar", null, null, null, false)).get(0).getTitle());
        assertEquals(1, eventService.search(new EventSearch("yarısı", null, null, null, false)).size());
        assertEquals(2, eventService.search(new EventSearch("İSTANBUL", null, null, null, false)).size());
        assertEquals(2, eventService.search(new EventSearch("konser", null, null, null, false)).size());
    }

    @ParameterizedTest(name = "{0} filtresi {1} etkinlik döndürür")
    @CsvSource({
            "today, 1",
            "tomorrow, 1",
            "weekend, 2",
            "'', 5"
    })
    @DisplayName("Tarih filtresi: bu akşam, yarın, hafta sonu (bugün 22 Aralık 2026 Salı)")
    @Tag("F-06")
    void search_filtersByDate(String when, int expectedCount) {
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW)).thenReturn(List.of(
                event("Bu Akşam", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 22, 21, 0), 100),
                event("Yarın", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 23, 21, 0), 100),
                event("Cumartesi", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 26, 21, 0), 100),
                event("Pazar", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 27, 21, 0), 100),
                event("Gelecek Hafta", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 30, 21, 0), 100)));

        List<Event> result = eventService.search(new EventSearch(null, null, null, when, false));

        assertEquals(expectedCount, result.size());
    }

    @Test
    @DisplayName("Organizatör başka organizatörün etkinliğini güncelleyemez")
    @Tag("F-08")
    @Tag("G-04")
    void update_byAnotherOrganizer_isDenied() {
        Event event = event("Hamlet", "Kent Tiyatrosu", "Gar Sahnesi", NOW.plusDays(4), 320);
        when(eventRepository.findById(5L)).thenReturn(Optional.of(event));

        assertThrows(EventAccessDeniedException.class,
                () -> eventService.update(5L, new EventForm(), "baska@eventify.local", false));
        verify(eventRepository, never()).save(any());
    }

    @Test
    @DisplayName("Admin herhangi bir etkinliği silebilir ve silme işlem kaydına yazılır")
    @Tag("F-08")
    @Tag("F-25")
    void delete_byAdmin_isAllowed() {
        Event event = event("Hamlet", "Kent Tiyatrosu", "Gar Sahnesi", NOW.plusDays(4), 320);
        when(eventRepository.findById(5L)).thenReturn(Optional.of(event));

        eventService.delete(5L, "admin@eventify.local", true);

        verify(eventRepository).delete(event);
        verify(auditService).record(eq("admin@eventify.local"), eq(AuditAction.EVENT_DELETED), contains("Hamlet"));
    }

    @Test
    @DisplayName("Bilet satılmış etkinlik silinemez")
    @Tag("F-08")
    void delete_withSoldTickets_isRejected() {
        Event event = event("Hamlet", "Kent Tiyatrosu", "Gar Sahnesi", NOW.plusDays(4), 320);
        when(eventRepository.findById(5L)).thenReturn(Optional.of(event));
        when(ticketRepository.existsByEventId(5L)).thenReturn(true);

        assertThrows(EventHasTicketsException.class, () -> eventService.delete(5L, "admin@eventify.local", true));
        verify(eventRepository, never()).delete(any());
    }

    private Event event(String title, String artistName, String venueName, LocalDateTime startsAt, int price) {
        return new Event(title, null, new Category("Konser", "kategori-konser.jpg"), new Artist(artistName, null),
                new Venue(venueName, "İstanbul", 5, 10), organizer, startsAt, price);
    }
}
