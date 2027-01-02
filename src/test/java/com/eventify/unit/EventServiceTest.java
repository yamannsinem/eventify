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
import com.eventify.event.EventSearch;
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
    @DisplayName("Arama metni etkinlik adı, sanatçı, mekan, şehir veya kategoride büyük küçük harf ve Türkçe karakter fark etmeden aranır")
    @Tag("F-06")
    void search_matchesTitleArtistOrVenue_ignoringCase() {
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW)).thenReturn(List.of(
                event("Gece Yarısı Caz", "Caz Orkestrası", "Liman Sahnesi", NOW.plusDays(2), 450),
                event("Hamlet", "Kent Tiyatrosu", "Gar Sahnesi", NOW.plusDays(4), 320)));

        assertEquals("Hamlet", eventService.search(new EventSearch("KENT", null, null, null, false)).get(0).getTitle());
        assertEquals("Hamlet", eventService.search(new EventSearch("gar", null, null, null, false)).get(0).getTitle());
        assertEquals(1, eventService.search(new EventSearch("yarısı", null, null, null, false)).size());
        assertEquals(1, eventService.search(new EventSearch("gece yarisi", null, null, null, false)).size());
        assertEquals(1, eventService.search(new EventSearch("CAZ ORKESTRASI", null, null, null, false)).size());
        assertEquals(2, eventService.search(new EventSearch("İSTANBUL", null, null, null, false)).size());
        assertEquals(2, eventService.search(new EventSearch("konser", null, null, null, false)).size());
    }

    @ParameterizedTest(name = "{0} filtresi {1} etkinlik döndürür")
    @CsvSource({
            "today, 1",
            "tomorrow, 1",
            "weekend, 2",
            "week, 4",
            "month, 5",
            "nextmonth, 1",
            "'', 6"
    })
    @DisplayName("Tarih filtresi: bugün, yarın, hafta sonu, bu hafta, bu ay, gelecek ay (bugün 22 Aralık 2026 Salı)")
    @Tag("F-06")
    void search_filtersByDate(String when, int expectedCount) {
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW)).thenReturn(datedEvents());

        List<Event> result = eventService.search(new EventSearch(null, null, null, when, false));

        assertEquals(expectedCount, result.size());
    }

    @Test
    @DisplayName("Tarih aralığı filtresi iki ucu da dahil eder, başlangıç ile bitiş ters girilse de çalışır")
    @Tag("F-06")
    void search_filtersByDateRange_evenWhenDatesAreSwapped() {
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW)).thenReturn(datedEvents());
        LocalDate saturday = LocalDate.of(2026, 12, 26);
        LocalDate wednesday = LocalDate.of(2026, 12, 30);

        List<Event> ordered = eventService.search(new EventSearch(null, null, null, "range", false, saturday, wednesday));
        List<Event> swapped = eventService.search(new EventSearch(null, null, null, "range", false, wednesday, saturday));
        List<Event> fromOnly = eventService.search(new EventSearch(null, null, null, "range", false, wednesday, null));

        assertEquals(List.of("Cumartesi", "Pazar", "Gelecek Hafta"), ordered.stream().map(Event::getTitle).toList());
        assertEquals(ordered, swapped);
        assertEquals(List.of("Gelecek Hafta", "Ocak"), fromOnly.stream().map(Event::getTitle).toList());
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

    private List<Event> datedEvents() {
        return List.of(
                event("Bu Akşam", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 22, 21, 0), 100),
                event("Yarın", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 23, 21, 0), 100),
                event("Cumartesi", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 26, 21, 0), 100),
                event("Pazar", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 27, 21, 0), 100),
                event("Gelecek Hafta", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 30, 21, 0), 100),
                event("Ocak", "Sanatçı", "Mekan", LocalDateTime.of(2027, 1, 5, 21, 0), 100));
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
        verify(eventRepository, never()).delete(any());
    }

    private Event event(String title, String artistName, String venueName, LocalDateTime startsAt, int price) {
        return new Event(title, null, new Category("Konser", "kategori-konser.jpg"), new Artist(artistName, null),
                new Venue(venueName, "İstanbul", 5, 10), organizer, startsAt, price);
    }

    @ParameterizedTest(name = "metin={0}, şehir={1}, kategori={2}, ücretsiz={3} -> {4} etkinlik")
    @CsvSource({
            "'', '', '', false, 5",
            "'', İstanbul, '', false, 3",
            "'', izmir, '', false, 1",
            "'', '', Tiyatro, false, 2",
            "'', İstanbul, Konser, false, 2",
            "'', '', '', true, 2",
            "'', Ankara, '', true, 1",
            "rock, İstanbul, Konser, false, 1",
            "rock, Ankara, '', false, 0",
            "'', Bursa, '', false, 0"
    })
    @DisplayName("Arama filtreleri birlikte kullanılır: metin, şehir, kategori ve yalnızca ücretsiz")
    @Tag("F-06")
    void search_combinesTextCityCategoryAndFreeFilters(String q, String city, String category, boolean free, int expected) {
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW)).thenReturn(List.of(
                eventAt("Rock Gecesi", "İstanbul", "Konser", 450),
                eventAt("Akustik Akşam", "İstanbul", "Konser", 0),
                eventAt("Hamlet", "İstanbul", "Tiyatro", 320),
                eventAt("Cimri", "Ankara", "Tiyatro", 0),
                eventAt("Caz Gecesi", "İzmir", "Konser", 250)));

        List<Event> result = eventService.search(new EventSearch(q, city, category, null, free));

        assertEquals(expected, result.size());
    }

    @ParameterizedTest(name = "\"{0}\" araması \"{1}\" etkinliğini bulur")
    @CsvSource({
            "kagit, Kâğıt Ev",
            "hikaye, Hikâye Gecesi",
            "milli, Millî Parklar Sergisi",
            "mahkum, Mahkûm",
            "cocuk, Çocuk Tiyatrosu",
            "ozel, Özel Gösterim",
            "sarki, Şarkılar",
            "gunes, Güneş Festivali",
            "ISIK, Işık Gösterisi"
    })
    @DisplayName("Arama Türkçe harfleri ve şapkalı harfleri (â, î, û) düz harf gibi eşleştirir")
    @Tag("F-06")
    void search_matchesTurkishAndCircumflexLetters(String query, String title) {
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW)).thenReturn(List.of(
                event(title, "Sanatçı", "Mekan", NOW.plusDays(2), 100),
                event("Başka Etkinlik", "Sanatçı", "Mekan", NOW.plusDays(3), 100)));

        List<Event> result = eventService.search(new EventSearch(query, null, null, null, false));

        assertEquals(List.of(title), result.stream().map(Event::getTitle).toList());
    }

    @Test
    @DisplayName("Pazar günü hafta sonu filtresi yalnızca o günün etkinliklerini gösterir, gelecek hafta sonunu göstermez")
    @Tag("F-06")
    void weekendFilter_onSunday_showsOnlyThatSunday() {
        LocalDateTime sundayNoon = LocalDateTime.of(2026, 12, 27, 12, 0);
        EventService onSunday = new EventService(eventRepository, categoryRepository, artistRepository,
                venueRepository, userRepository, ticketRepository,
                Clock.fixed(sundayNoon.atZone(ISTANBUL).toInstant(), ISTANBUL));
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(sundayNoon)).thenReturn(List.of(
                event("Bu Akşam", "Sanatçı", "Mekan", LocalDateTime.of(2026, 12, 27, 21, 0), 100),
                event("Gelecek Cumartesi", "Sanatçı", "Mekan", LocalDateTime.of(2027, 1, 2, 21, 0), 100)));

        List<Event> result = onSunday.search(new EventSearch(null, null, null, "weekend", false));

        assertEquals(List.of("Bu Akşam"), result.stream().map(Event::getTitle).toList());
    }

    private Event eventAt(String title, String city, String category, int price) {
        return new Event(title, null, new Category(category, "kategori-konser.jpg"), new Artist("Sanatçı", null),
                new Venue("Mekan", city, 5, 10), organizer, NOW.plusDays(2), price);
    }
}
