package com.eventify.unit;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.CityCount;
import com.eventify.event.Event;
import com.eventify.event.EventAccessDeniedException;
import com.eventify.event.EventForm;
import com.eventify.event.EventHasTicketsException;
import com.eventify.event.EventRepository;
import com.eventify.event.EventSpecifications;
import com.eventify.event.EventService;
import com.eventify.event.PriceZone;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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

    private EventService eventService;

    private final User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        eventService = new EventService(eventRepository, categoryRepository, artistRepository,
                venueRepository, userRepository, ticketRepository, clock);
    }




    @Test
    @DisplayName("Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak verir")
    @Tag("F-06")
    void cityCounts_listsCitiesWithUpcomingEvents_busiestFirst() {
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW)).thenReturn(List.of(
                eventIn("İzmir"), eventIn("Ankara"), eventIn("İstanbul"), eventIn("Ankara"), eventIn("İstanbul"),
                eventIn("İstanbul"), eventIn("Bursa")));

        List<CityCount> cities = eventService.cityCounts();

        assertEquals(List.of(new CityCount("İstanbul", 3), new CityCount("Ankara", 2), new CityCount("Bursa", 1),
                new CityCount("İzmir", 1)), cities);
    }

    @Test
    @DisplayName("Salon ön, orta ve arka olarak üç fiyat kategorisine ayrılır, boş kategori standart fiyatı kullanır")
    @Tag("F-11")
    void priceZones_splitRowsIntoThreeCategories() {
        Event event = new Event("Konser", null, new Category("Konser", "kategori-konser.jpg"), new Artist("Sanatçı", null),
                new Venue("Salon", "İstanbul", 9, 10), organizer, NOW.plusDays(3), 300);
        assertFalse(event.hasPriceZones());
        assertEquals(300, event.priceForSeat("A1"));

        event.setZonePrices(900, 600);

        assertTrue(event.hasPriceZones());
        assertEquals(900, event.priceForSeat("C10"));
        assertEquals(600, event.priceForSeat("D1"));
        assertEquals(300, event.priceForSeat("I5"));
        assertEquals(300, event.getMinPrice());
        assertEquals(List.of(new PriceZone(1, "A-C", 900), new PriceZone(2, "D-F", 600), new PriceZone(3, "G-I", 300)),
                event.getPriceZones());

        event.setZonePrices(null, 450);
        assertEquals(300, event.priceForSeat("A1"));
        assertEquals(450, event.priceForSeat("E1"));
    }


    private Event eventIn(String city) {
        return new Event("Etkinlik", null, new Category("Konser", "kategori-konser.jpg"), new Artist("Sanatçı", null),
                new Venue("Mekan", city, 5, 10), organizer, NOW.plusDays(2), 100);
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
    @DisplayName("Bilet satılmış etkinlik silinemez")
    @Tag("F-08")
    void delete_withSoldTickets_isRejected() {
        Event event = event("Hamlet", "Kent Tiyatrosu", "Gar Sahnesi", NOW.plusDays(4), 320);
        when(eventRepository.findById(5L)).thenReturn(Optional.of(event));
        when(ticketRepository.existsByEventId(5L)).thenReturn(true);

        assertThrows(EventHasTicketsException.class, () -> eventService.delete(5L, "admin@eventify.local", true));
        verify(eventRepository, never()).delete(any(Event.class));
    }

    private Event event(String title, String artistName, String venueName, LocalDateTime startsAt, int price) {
        return new Event(title, null, new Category("Konser", "kategori-konser.jpg"), new Artist(artistName, null),
                new Venue(venueName, "İstanbul", 5, 10), organizer, startsAt, price);
    }

    @ParameterizedTest(name = "{0} filtresi [{1}, {2}) aralığını verir")
    @CsvSource({
            "today, 2026-12-22, 2026-12-23",
            "tomorrow, 2026-12-23, 2026-12-24",
            "weekend, 2026-12-26, 2026-12-28",
            "week, , 2026-12-28",
            "month, 2026-12-01, 2027-01-01",
            "nextmonth, 2027-01-01, 2027-02-01",
            "'', , "
    })
    @DisplayName("Tarih filtresi gün aralığına çevrilir: bugün, yarın, hafta sonu, bu hafta, bu ay, gelecek ay (bugün 22 Aralık 2026 Salı)")
    @Tag("F-06")
    void dateWindow_coversEachDateFilter(String when, LocalDate start, LocalDate endExclusive) {
        EventSpecifications.DateWindow window = EventSpecifications.window(when, NOW.toLocalDate());

        assertEquals(start, window.start());
        assertEquals(endExclusive, window.endExclusive());
    }

    @Test
    @DisplayName("Pazar günü hafta sonu o günün hafta sonudur; tarih aralığı iki ucu da kapsar, ters girilse de çalışır")
    @Tag("F-06")
    void weekendOnSunday_andDateRangeBothEnds() {
        LocalDate sunday = LocalDate.of(2026, 12, 27);
        LocalDate saturday = LocalDate.of(2026, 12, 26);
        LocalDate wednesday = LocalDate.of(2026, 12, 30);

        assertEquals(new EventSpecifications.DateWindow(saturday, sunday.plusDays(1)), EventSpecifications.window("weekend", sunday));
        assertEquals(new EventSpecifications.DateWindow(saturday, wednesday.plusDays(1)), EventSpecifications.range(saturday, wednesday));
        assertEquals(EventSpecifications.range(saturday, wednesday), EventSpecifications.range(wednesday, saturday));
        assertEquals(new EventSpecifications.DateWindow(wednesday, null), EventSpecifications.range(wednesday, null));
    }
}
