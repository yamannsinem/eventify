package com.eventify.ai.generated;

import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.NotFoundException;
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

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@Tag("AI")
@DisplayName("AI kapsam testi: FollowService")
class FollowServiceAiTest {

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

    private Clock clock;
    private FollowService followService;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(Instant.parse("2026-12-22T09:00:00Z"), ZoneId.of("Europe/Istanbul"));
        followService = new FollowService(
                artistFollowRepository,
                categoryFollowRepository,
                favoriteRepository,
                artistRepository,
                categoryRepository,
                eventRepository,
                userRepository,
                clock
        );
    }

    @Test
    @DisplayName("Kategori takip edilirken kategori bulunamazsa NotFoundException fırlatılır")
    @Tag("F-17")
    void followCategory_categoryNotFound_throwsNotFoundException() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                followService.followCategory("user@eventify.local", 999L)
        );

        assertEquals("Kategori bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Favoriye ekleme sırasında etkinlik bulunamazsa NotFoundException fırlatılır")
    @Tag("F-19")
    void toggleFavorite_eventNotFound_throwsNotFoundException() {
        when(favoriteRepository.findByOwnerEmailIgnoreCaseAndEventId("user@eventify.local", 999L))
                .thenReturn(Optional.empty());
        when(eventRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                followService.toggleFavorite("user@eventify.local", 999L)
        );

        assertEquals("Etkinlik bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Kategori takip edilirken kullanıcı bulunamazsa NotFoundException fırlatılır")
    @Tag("F-17")
    void followCategory_userNotFound_throwsNotFoundException() {
        Category category = new Category("Müzik", "muzik.jpg");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryFollowRepository.findByFollowerEmailIgnoreCaseAndCategoryId("bilinmeyen@eventify.local", 1L))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("bilinmeyen@eventify.local")).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                followService.followCategory("bilinmeyen@eventify.local", 1L)
        );

        assertEquals("Kullanıcı bulunamadı", exception.getMessage());
    }

    @Test
    @DisplayName("Favoriye ekleme sırasında kullanıcı bulunamazsa NotFoundException fırlatılır")
    @Tag("F-19")
    void toggleFavorite_userNotFound_throwsNotFoundException() {
        Event event = org.mockito.Mockito.mock(Event.class);
        when(favoriteRepository.findByOwnerEmailIgnoreCaseAndEventId("bilinmeyen@eventify.local", 1L))
                .thenReturn(Optional.empty());
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(userRepository.findByEmailIgnoreCase("bilinmeyen@eventify.local")).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                followService.toggleFavorite("bilinmeyen@eventify.local", 1L)
        );

        assertEquals("Kullanıcı bulunamadı", exception.getMessage());
    }
}
