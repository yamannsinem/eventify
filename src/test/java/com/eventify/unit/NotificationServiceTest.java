package com.eventify.unit;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.NotFoundException;
import com.eventify.event.Venue;
import com.eventify.follow.ArtistFollow;
import com.eventify.follow.ArtistFollowRepository;
import com.eventify.follow.CategoryFollow;
import com.eventify.follow.CategoryFollowRepository;
import com.eventify.follow.Notification;
import com.eventify.follow.NotificationRepository;
import com.eventify.follow.NotificationService;
import com.eventify.user.Role;
import com.eventify.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService birim testleri")
class NotificationServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 24, 12, 0);

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ArtistFollowRepository artistFollowRepository;

    @Mock
    private CategoryFollowRepository categoryFollowRepository;

    @Captor
    private ArgumentCaptor<Iterable<Notification>> savedCaptor;

    private NotificationService notificationService;

    private final User ayse = new User("Ayşe", "ayse@eventify.local", "hash", Role.USER);
    private final User can = new User("Can", "can@eventify.local", "hash", Role.USER);
    private final Artist artist = new Artist("Gri Kuşlar", null);
    private final Category category = new Category("Konser", "kategori-konser.jpg");
    private Event event;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        notificationService = new NotificationService(notificationRepository, artistFollowRepository,
                categoryFollowRepository, clock);
        ReflectionTestUtils.setField(artist, "id", 3L);
        ReflectionTestUtils.setField(category, "id", 4L);
        User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);
        event = new Event("Trabzon Rock Gecesi", null, category, artist, new Venue("Arena", "Trabzon", 5, 10),
                organizer, NOW.plusDays(10), 400);
        ReflectionTestUtils.setField(event, "id", 9L);
    }

    @Test
    @DisplayName("Sanatçıyı ve kategoriyi birlikte takip eden müşteriye tek bildirim gider")
    @Tag("F-18")
    void notifyFollowers_sendsOneNotificationPerCustomer() {
        when(artistFollowRepository.findByArtistId(3L)).thenReturn(List.of(new ArtistFollow(ayse, artist, NOW)));
        when(categoryFollowRepository.findByCategoryId(4L)).thenReturn(List.of(
                new CategoryFollow(ayse, category, NOW),
                new CategoryFollow(can, category, NOW)));

        int sent = notificationService.notifyFollowers(event);

        assertEquals(2, sent);
        List<Notification> saved = captureSaved();
        assertEquals(ayse, saved.get(0).getRecipient());
        assertEquals("Takip ettiğin Gri Kuşlar için yeni etkinlik: Trabzon Rock Gecesi", saved.get(0).getMessage());
        assertEquals(can, saved.get(1).getRecipient());
        assertEquals("Takip ettiğin Konser kategorisinde yeni etkinlik: Trabzon Rock Gecesi", saved.get(1).getMessage());
        assertFalse(saved.get(1).isRead());
        assertEquals(NOW, saved.get(1).getCreatedAt());
    }

    @Test
    @DisplayName("Takipçisi olmayan etkinlik için bildirim oluşmaz")
    @Tag("F-18")
    void notifyFollowers_withoutFollowers_sendsNothing() {
        when(artistFollowRepository.findByArtistId(3L)).thenReturn(List.of());
        when(categoryFollowRepository.findByCategoryId(4L)).thenReturn(List.of());

        assertEquals(0, notificationService.notifyFollowers(event));
        assertTrue(captureSaved().isEmpty());
    }

    @Test
    @DisplayName("Müşteri kendi bildirimini açınca bildirim okundu olur ve etkinliğe gider")
    @Tag("F-18")
    void open_ownNotification_marksRead() {
        Notification notification = new Notification(ayse, event, "mesaj", NOW);
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));

        Long eventId = notificationService.open(1L, "AYSE@eventify.local");

        assertEquals(9L, eventId);
        assertTrue(notification.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    @DisplayName("Başka müşterinin bildirimi açılamaz ve okunmamış kalır")
    @Tag("F-18")
    @Tag("G-04")
    void open_otherCustomersNotification_isDenied() {
        Notification notification = new Notification(ayse, event, "mesaj", NOW);
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));

        assertThrows(AccessDeniedException.class, () -> notificationService.open(1L, "can@eventify.local"));
        assertFalse(notification.isRead());
        verify(notificationRepository, never()).save(notification);
    }

    @Test
    @DisplayName("Olmayan bildirim açılmak istenirse bulunamadı hatası verilir")
    @Tag("F-18")
    void open_missingNotification_throwsNotFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> notificationService.open(99L, "ayse@eventify.local"));
    }

    @Test
    @DisplayName("Tümünü okundu işaretle, okunmamış bütün bildirimleri okundu yapar")
    @Tag("F-18")
    void markAllRead_marksEveryUnreadNotification() {
        List<Notification> unread = List.of(
                new Notification(ayse, event, "bir", NOW),
                new Notification(ayse, event, "iki", NOW));
        when(notificationRepository.findByRecipientEmailIgnoreCaseAndReadFalse("ayse@eventify.local")).thenReturn(unread);

        assertEquals(2, notificationService.markAllRead("ayse@eventify.local"));
        assertTrue(unread.stream().allMatch(Notification::isRead));
    }

    private List<Notification> captureSaved() {
        verify(notificationRepository).saveAll(savedCaptor.capture());
        List<Notification> saved = new ArrayList<>();
        savedCaptor.getValue().forEach(saved::add);
        return saved;
    }
}
