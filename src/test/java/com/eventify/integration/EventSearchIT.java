package com.eventify.integration;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.EventSearch;
import com.eventify.event.EventService;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Veritabanında etkinlik arama entegrasyon testleri (F-06)")
class EventSearchIT {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 22, 12, 0);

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
    private TicketRepository ticketRepository;

    private EventService eventService;
    private User organizer;

    @BeforeEach
    void setUp() {
        cleanUp();
        organizer = userRepository.save(new User("Ayşe Organizatör", "ayse@eventify.local", "hash", Role.ORGANIZER));
        eventService = serviceAt(NOW);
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
    @DisplayName("Arama filtreleri veritabanında birlikte uygulanır: metin, şehir, kategori ve yalnızca ücretsiz")
    @Tag("F-06")
    void search_combinesTextCityCategoryAndFreeFilters(String q, String city, String category, boolean free, int expected) {
        event("Rock Gecesi", "Gri Kuşlar", "Harbiye", "İstanbul", "Konser", NOW.plusDays(2), 450);
        event("Akustik Akşam", "Deniz Aksoy", "Kulis", "İstanbul", "Konser", NOW.plusDays(3), 0);
        event("Hamlet", "Kent Tiyatrosu", "Gar Sahnesi", "İstanbul", "Tiyatro", NOW.plusDays(4), 320);
        event("Cimri", "Devlet Tiyatrosu", "Küçük Sahne", "Ankara", "Tiyatro", NOW.plusDays(5), 0);
        event("Caz Gecesi", "Caz Orkestrası", "Arena", "İzmir", "Konser", NOW.plusDays(6), 250);

        List<Event> result = eventService.search(new EventSearch(q, city, category, null, free), 0).getContent();

        assertEquals(expected, result.size());
    }

    @ParameterizedTest(name = "\"{0}\" araması \"{1}\" etkinliğini bulur")
    @CsvSource({
            "kagit, Kâğıt Ev",
            "milli, Millî Parklar Sergisi",
            "mahkum, Mahkûm",
            "cocuk, Çocuk Tiyatrosu",
            "ISIK, Işık Gösterisi",
            "İSTANBUL, Işık Gösterisi",
            "gri kuslar, Kâğıt Ev",
            "SAHNE, Mahkûm"
    })
    @DisplayName("Arama etkinlik adı, sanatçı, mekan ve şehirde Türkçe harf, şapkalı harf ve büyük küçük harf farkı gözetmez")
    @Tag("F-06")
    void search_matchesTurkishLettersInDatabase(String query, String expectedTitle) {
        event("Kâğıt Ev", "Gri Kuşlar", "Arena", "Ankara", "Konser", NOW.plusDays(1), 100);
        event("Millî Parklar Sergisi", "Doğa Derneği", "Galeri", "Bursa", "Aile", NOW.plusDays(2), 100);
        event("Mahkûm", "Kent Tiyatrosu", "Gar Sahnesi", "Ankara", "Tiyatro", NOW.plusDays(3), 100);
        event("Çocuk Tiyatrosu", "Masal Ekibi", "Park", "İzmir", "Aile", NOW.plusDays(4), 100);
        event("Işık Gösterisi", "Lazer Grubu", "Meydan", "İstanbul", "Festival", NOW.plusDays(5), 100);

        List<Event> result = eventService.search(new EventSearch(query, null, null, null, false), 0).getContent();

        assertEquals(List.of(expectedTitle), result.stream().map(Event::getTitle).toList());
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
    @DisplayName("Tarih filtresi veritabanında uygulanır, geçmiş etkinlik hiç listelenmez (bugün 22 Aralık 2026 Salı 12:00)")
    @Tag("F-06")
    void search_filtersByDate(String when, int expectedCount) {
        datedEvents();

        Page<Event> result = eventService.search(new EventSearch(null, null, null, when, false), 0);

        assertEquals(expectedCount, result.getTotalElements());
    }

    @Test
    @DisplayName("Tarih aralığı iki ucu da dahil eder, ters girilse de çalışır; Pazar günü hafta sonu yalnızca o günü gösterir")
    @Tag("F-06")
    void search_dateRange_andWeekendOnSunday() {
        datedEvents();
        LocalDate saturday = LocalDate.of(2026, 12, 26);
        LocalDate wednesday = LocalDate.of(2026, 12, 30);

        List<String> ordered = titles(eventService.search(new EventSearch(null, null, null, "range", false, saturday, wednesday), 0));
        List<String> swapped = titles(eventService.search(new EventSearch(null, null, null, "range", false, wednesday, saturday), 0));
        List<String> sundayWeekend = titles(serviceAt(LocalDateTime.of(2026, 12, 27, 12, 0))
                .search(new EventSearch(null, null, null, "weekend", false), 0));

        assertEquals(List.of("Cumartesi", "Pazar", "Gelecek Hafta"), ordered);
        assertEquals(ordered, swapped);
        assertEquals(List.of("Pazar"), sundayWeekend);
    }

    @Test
    @DisplayName("Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir, toplam sayı bütün sonuçları gösterir")
    @Tag("F-06")
    void search_returnsTwelvePerPage_inDateOrder() {
        for (int i = 14; i >= 1; i--) {
            event("Konser " + i, "Sanatçı", "Mekan", "İstanbul", "Konser", NOW.plusDays(i), 100);
        }

        Page<Event> first = eventService.search(EventSearch.all(), 0);
        Page<Event> second = eventService.search(EventSearch.all(), 1);

        assertEquals(14, first.getTotalElements());
        assertEquals(2, first.getTotalPages());
        assertEquals(12, first.getContent().size());
        assertEquals("Konser 1", first.getContent().get(0).getTitle());
        assertEquals(List.of("Konser 13", "Konser 14"), titles(second));
        assertEquals(14, eventService.searchAll(EventSearch.all()).size());
    }

    private void datedEvents() {
        event("Dün", "Sanatçı", "Mekan", "İstanbul", "Konser", LocalDateTime.of(2026, 12, 21, 21, 0), 100);
        event("Bu Akşam", "Sanatçı", "Mekan", "İstanbul", "Konser", LocalDateTime.of(2026, 12, 22, 21, 0), 100);
        event("Yarın", "Sanatçı", "Mekan", "İstanbul", "Konser", LocalDateTime.of(2026, 12, 23, 21, 0), 100);
        event("Cumartesi", "Sanatçı", "Mekan", "İstanbul", "Konser", LocalDateTime.of(2026, 12, 26, 21, 0), 100);
        event("Pazar", "Sanatçı", "Mekan", "İstanbul", "Konser", LocalDateTime.of(2026, 12, 27, 21, 0), 100);
        event("Gelecek Hafta", "Sanatçı", "Mekan", "İstanbul", "Konser", LocalDateTime.of(2026, 12, 30, 21, 0), 100);
        event("Ocak", "Sanatçı", "Mekan", "İstanbul", "Konser", LocalDateTime.of(2027, 1, 5, 21, 0), 100);
    }

    private EventService serviceAt(LocalDateTime now) {
        return new EventService(eventRepository, categoryRepository, artistRepository, venueRepository,
                userRepository, ticketRepository, Clock.fixed(now.atZone(ISTANBUL).toInstant(), ISTANBUL));
    }

    private void event(String title, String artistName, String venueName, String city, String categoryName,
                       LocalDateTime startsAt, int price) {
        Category category = categoryRepository.findFirstByNameIgnoreCase(categoryName)
                .orElseGet(() -> categoryRepository.save(new Category(categoryName, "kategori-konser.jpg")));
        Artist artist = artistRepository.findAll().stream().filter(a -> a.getName().equals(artistName)).findFirst()
                .orElseGet(() -> artistRepository.save(new Artist(artistName, null)));
        Venue venue = venueRepository.save(new Venue(venueName, city, 5, 10));
        eventRepository.save(new Event(title, null, category, artist, venue, organizer, startsAt, price));
    }

    private static List<String> titles(Page<Event> page) {
        return page.getContent().stream().map(Event::getTitle).toList();
    }
}
