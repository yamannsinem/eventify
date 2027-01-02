package com.eventify.ai.generated;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventForm;
import com.eventify.event.EventRepository;
import com.eventify.event.EventService;
import com.eventify.event.NotFoundException;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@Tag("AI")
@DisplayName("AI kapsam testi: EventService")
class EventServiceAiTest {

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

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-22T09:00:00Z"), ZoneId.of("Europe/Istanbul"));

    @BeforeEach
    void setUp() {
        eventService = new EventService(
                eventRepository,
                categoryRepository,
                artistRepository,
                venueRepository,
                userRepository,
                ticketRepository,
                clock
        );
    }

    @Test
    @DisplayName("Etkinlik oluşturulurken organizatör e-postası bulunamazsa NotFoundException fırlatılır")
    @Tag("F-08")
    void create_userNotFound_throwsNotFoundException() {
        EventForm form = new EventForm();
        String organizerEmail = "bilinmeyen@eventify.local";
        when(userRepository.findByEmailIgnoreCase(organizerEmail)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> eventService.create(form, organizerEmail));
        assertEquals("Kullanıcı bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Etkinlik oluşturulurken kategori bulunamazsa NotFoundException fırlatılır")
    @Tag("F-08")
    void create_categoryNotFound_throwsNotFoundException() {
        EventForm form = new EventForm();
        ReflectionTestUtils.setField(form, "title", "Konser");
        ReflectionTestUtils.setField(form, "categoryId", 99L);
        String email = "org@eventify.local";
        User user = new User("Organizatör", email, "hash", Role.ORGANIZER);

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> eventService.create(form, email));
        assertEquals("Kategori bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Etkinlik oluşturulurken sanatçı bulunamazsa NotFoundException fırlatılır")
    @Tag("F-08")
    void create_artistNotFound_throwsNotFoundException() {
        EventForm form = new EventForm();
        ReflectionTestUtils.setField(form, "title", "Konser");
        ReflectionTestUtils.setField(form, "categoryId", 1L);
        ReflectionTestUtils.setField(form, "artistId", 99L);
        String email = "org@eventify.local";
        User user = new User("Organizatör", email, "hash", Role.ORGANIZER);
        Category category = new Category("Müzik", "concert.jpg");

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(artistRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> eventService.create(form, email));
        assertEquals("Sanatçı bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Etkinlik oluşturulurken mekan bulunamazsa NotFoundException fırlatılır")
    @Tag("F-08")
    void create_venueNotFound_throwsNotFoundException() {
        EventForm form = new EventForm();
        ReflectionTestUtils.setField(form, "title", "Konser");
        ReflectionTestUtils.setField(form, "categoryId", 1L);
        ReflectionTestUtils.setField(form, "artistId", 2L);
        ReflectionTestUtils.setField(form, "venueId", 99L);
        String email = "org@eventify.local";
        User user = new User("Organizatör", email, "hash", Role.ORGANIZER);
        Category category = new Category("Müzik", "concert.jpg");
        Artist artist = new Artist("Sanatçı", "Biyografi");

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(artistRepository.findById(2L)).thenReturn(Optional.of(artist));
        when(venueRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> eventService.create(form, email));
        assertEquals("Mekan bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Tüm bilgiler geçerli olduğunda etkinlik başarıyla oluşturulur ve kaydedilir")
    @Tag("F-08")
    void create_validForm_savesAndReturnsEvent() {
        EventForm form = new EventForm();
        ReflectionTestUtils.setField(form, "title", " Caz Gecesi ");
        ReflectionTestUtils.setField(form, "description", " Canlı performans ");
        ReflectionTestUtils.setField(form, "categoryId", 1L);
        ReflectionTestUtils.setField(form, "artistId", 2L);
        ReflectionTestUtils.setField(form, "venueId", 3L);
        ReflectionTestUtils.setField(form, "startsAt", LocalDateTime.parse("2026-12-25T20:00:00"));
        ReflectionTestUtils.setField(form, "price", 200);
        ReflectionTestUtils.setField(form, "frontPrice", 400);
        ReflectionTestUtils.setField(form, "middlePrice", 300);
        ReflectionTestUtils.setField(form, "imageName", "concert.jpg");

        String email = "org@eventify.local";
        User user = new User("Organizatör", email, "hash", Role.ORGANIZER);
        Category category = new Category("Müzik", "concert.jpg");
        Artist artist = new Artist("Sanatçı", "Biyografi");
        Venue venue = new Venue("Salon", "İstanbul", 10, 20);

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(artistRepository.findById(2L)).thenReturn(Optional.of(artist));
        when(venueRepository.findById(3L)).thenReturn(Optional.of(venue));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event created = eventService.create(form, email);

        assertNotNull(created);
        assertEquals("Caz Gecesi", created.getTitle());
        assertEquals("Canlı performans", created.getDescription());
        assertEquals(200, created.getPrice());
        verify(eventRepository).save(any(Event.class));
    }
}
