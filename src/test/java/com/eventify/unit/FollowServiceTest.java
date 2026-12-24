package com.eventify.unit;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.NotFoundException;
import com.eventify.event.Venue;
import com.eventify.follow.ArtistFollow;
import com.eventify.follow.ArtistFollowRepository;
import com.eventify.follow.CategoryFollow;
import com.eventify.follow.CategoryFollowRepository;
import com.eventify.follow.Favorite;
import com.eventify.follow.FavoriteRepository;
import com.eventify.follow.FollowService;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("FollowService birim testleri")
class FollowServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 24, 12, 0);
    private static final String EMAIL = "musteri@eventify.local";

    @Mock
    private ArtistFollowRepository artistFollowRepository;

    @Mock
    private CategoryFollowRepository categoryFollowRepository;

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    private FollowService followService;

    private final User customer = new User("Müşteri", EMAIL, "hash", Role.USER);
    private final User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);
    private final Artist griKuslar = artist(1L, "Gri Kuşlar");
    private final Artist baskaSanatci = artist(2L, "Başka Sanatçı");
    private final Category tiyatro = category(10L, "Tiyatro");
    private final Category konser = category(11L, "Konser");

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        followService = new FollowService(artistFollowRepository, categoryFollowRepository, favoriteRepository,
                artistRepository, categoryRepository, eventRepository, userRepository, clock);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(customer));
        when(artistRepository.findById(1L)).thenReturn(Optional.of(griKuslar));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(tiyatro));
    }

    @Test
    @DisplayName("Sanatçı ilk kez takip edilince takip kaydı oluşur")
    @Tag("F-16")
    void followArtist_createsFollow() {
        when(artistFollowRepository.findByFollowerEmailIgnoreCaseAndArtistId(EMAIL, 1L)).thenReturn(Optional.empty());

        followService.followArtist(EMAIL, 1L);

        verify(artistFollowRepository).save(any(ArtistFollow.class));
    }

    @Test
    @DisplayName("Zaten takip edilen sanatçı ikinci kez kaydedilmez")
    @Tag("F-16")
    void followArtist_isIdempotent() {
        when(artistFollowRepository.findByFollowerEmailIgnoreCaseAndArtistId(EMAIL, 1L))
                .thenReturn(Optional.of(new ArtistFollow(customer, griKuslar, NOW)));

        followService.followArtist(EMAIL, 1L);

        verify(artistFollowRepository, never()).save(any(ArtistFollow.class));
    }

    @Test
    @DisplayName("Olmayan sanatçı takip edilemez")
    @Tag("F-16")
    void followArtist_unknownArtist_throwsNotFound() {
        when(artistRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> followService.followArtist(EMAIL, 404L));
        verify(artistFollowRepository, never()).save(any(ArtistFollow.class));
    }

    @Test
    @DisplayName("Zaten takip edilen kategori ikinci kez kaydedilmez")
    @Tag("F-17")
    void followCategory_isIdempotent() {
        when(categoryFollowRepository.findByFollowerEmailIgnoreCaseAndCategoryId(EMAIL, 10L))
                .thenReturn(Optional.of(new CategoryFollow(customer, tiyatro, NOW)));

        followService.followCategory(EMAIL, 10L);

        verify(categoryFollowRepository, never()).save(any(CategoryFollow.class));
    }

    @Test
    @DisplayName("Favoride olmayan etkinlik favoriye eklenir")
    @Tag("F-19")
    void toggleFavorite_addsWhenMissing() {
        Event event = event(5L, griKuslar, konser, NOW.plusDays(2));
        when(favoriteRepository.findByOwnerEmailIgnoreCaseAndEventId(EMAIL, 5L)).thenReturn(Optional.empty());
        when(eventRepository.findById(5L)).thenReturn(Optional.of(event));

        assertTrue(followService.toggleFavorite(EMAIL, 5L));
        verify(favoriteRepository).save(any(Favorite.class));
    }

    @Test
    @DisplayName("Favorideki etkinliğe tekrar basılınca favoriden çıkar")
    @Tag("F-19")
    void toggleFavorite_removesWhenPresent() {
        Favorite favorite = new Favorite(customer, event(5L, griKuslar, konser, NOW.plusDays(2)), NOW);
        when(favoriteRepository.findByOwnerEmailIgnoreCaseAndEventId(EMAIL, 5L)).thenReturn(Optional.of(favorite));

        assertFalse(followService.toggleFavorite(EMAIL, 5L));
        verify(favoriteRepository).delete(favorite);
        verify(favoriteRepository, never()).save(any(Favorite.class));
    }

    @Test
    @DisplayName("Senin için akışı yalnızca takip edilen sanatçı ve kategorinin etkinliklerini gösterir")
    @Tag("F-20")
    void feed_containsOnlyFollowedArtistsAndCategories() {
        Event sanatcidan = event(1L, griKuslar, konser, NOW.plusDays(1));
        Event kategoriden = event(2L, baskaSanatci, tiyatro, NOW.plusDays(2));
        Event ilgisiz = event(3L, baskaSanatci, konser, NOW.plusDays(3));
        when(artistFollowRepository.findByFollowerEmailIgnoreCaseOrderByCreatedAtDesc(EMAIL))
                .thenReturn(List.of(new ArtistFollow(customer, griKuslar, NOW)));
        when(categoryFollowRepository.findByFollowerEmailIgnoreCaseOrderByCreatedAtDesc(EMAIL))
                .thenReturn(List.of(new CategoryFollow(customer, tiyatro, NOW)));
        when(eventRepository.findByStartsAtAfterOrderByStartsAtAsc(NOW))
                .thenReturn(List.of(sanatcidan, kategoriden, ilgisiz));

        assertEquals(List.of(sanatcidan, kategoriden), followService.feed(EMAIL));
    }

    @Test
    @DisplayName("Hiçbir şey takip etmeyen müşterinin akışı boştur")
    @Tag("F-20")
    void feed_withoutFollows_isEmpty() {
        when(artistFollowRepository.findByFollowerEmailIgnoreCaseOrderByCreatedAtDesc(EMAIL)).thenReturn(List.of());
        when(categoryFollowRepository.findByFollowerEmailIgnoreCaseOrderByCreatedAtDesc(EMAIL)).thenReturn(List.of());

        assertTrue(followService.feed(EMAIL).isEmpty());
        verifyNoInteractions(eventRepository);
    }

    private Event event(Long id, Artist artist, Category category, LocalDateTime startsAt) {
        Event event = new Event("Etkinlik " + id, null, category, artist, new Venue("Sahne", "İstanbul", 5, 10),
                organizer, startsAt, 200);
        ReflectionTestUtils.setField(event, "id", id);
        return event;
    }

    private static Artist artist(Long id, String name) {
        Artist artist = new Artist(name, null);
        ReflectionTestUtils.setField(artist, "id", id);
        return artist;
    }

    private static Category category(Long id, String name) {
        Category category = new Category(name, "kategori-konser.jpg");
        ReflectionTestUtils.setField(category, "id", id);
        return category;
    }
}
