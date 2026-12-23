package com.eventify.follow;

import com.eventify.event.Event;
import com.eventify.event.NotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ArtistFollowRepository artistFollowRepository;
    private final CategoryFollowRepository categoryFollowRepository;
    private final Clock clock;

    public NotificationService(NotificationRepository notificationRepository,
                               ArtistFollowRepository artistFollowRepository,
                               CategoryFollowRepository categoryFollowRepository,
                               Clock clock) {
        this.notificationRepository = notificationRepository;
        this.artistFollowRepository = artistFollowRepository;
        this.categoryFollowRepository = categoryFollowRepository;
        this.clock = clock;
    }

    @Transactional
    public int notifyFollowers(Event event) {
        LocalDateTime now = LocalDateTime.now(clock);
        Map<String, Notification> notifications = new LinkedHashMap<>();
        for (ArtistFollow follow : artistFollowRepository.findByArtistId(event.getArtist().getId())) {
            notifications.putIfAbsent(key(follow.getFollower().getEmail()), new Notification(follow.getFollower(), event,
                    "Takip ettiğin " + event.getArtist().getName() + " için yeni etkinlik: " + event.getTitle(), now));
        }
        for (CategoryFollow follow : categoryFollowRepository.findByCategoryId(event.getCategory().getId())) {
            notifications.putIfAbsent(key(follow.getFollower().getEmail()), new Notification(follow.getFollower(), event,
                    "Takip ettiğin " + event.getCategory().getName() + " kategorisinde yeni etkinlik: " + event.getTitle(), now));
        }
        notificationRepository.saveAll(notifications.values());
        return notifications.size();
    }

    @Transactional(readOnly = true)
    public List<Notification> list(String email) {
        return notificationRepository.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    @Transactional(readOnly = true)
    public long unreadCount(String email) {
        return notificationRepository.countByRecipientEmailIgnoreCaseAndReadFalse(email);
    }

    @Transactional
    public Long open(Long id, String email) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bildirim bulunamadı"));
        if (!notification.getRecipient().getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Bu bildirim sana ait değil");
        }
        notification.markRead();
        notificationRepository.save(notification);
        return notification.getEvent().getId();
    }

    @Transactional
    public int markAllRead(String email) {
        List<Notification> unread = notificationRepository.findByRecipientEmailIgnoreCaseAndReadFalse(email);
        unread.forEach(Notification::markRead);
        notificationRepository.saveAll(unread);
        return unread.size();
    }

    private static String key(String email) {
        return email.toLowerCase(Locale.ROOT);
    }
}
