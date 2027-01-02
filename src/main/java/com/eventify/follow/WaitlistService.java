package com.eventify.follow;

import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.NotFoundException;
import com.eventify.ticket.SeatReleasedEvent;
import com.eventify.ticket.TicketService;
import com.eventify.user.User;
import com.eventify.user.UserNotFoundException;
import com.eventify.user.UserRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WaitlistService {

    private final WaitlistRepository waitlistRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final TicketService ticketService;
    private final Clock clock;

    public WaitlistService(WaitlistRepository waitlistRepository, EventRepository eventRepository,
                           UserRepository userRepository, NotificationRepository notificationRepository,
                           TicketService ticketService, Clock clock) {
        this.waitlistRepository = waitlistRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.ticketService = ticketService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public boolean isSoldOut(Event event) {
        return ticketService.takenSeats(event.getId()).size() >= event.getVenue().getCapacity();
    }

    @Transactional
    public WaitlistEntry join(Long eventId, String email) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Etkinlik bulunamadı"));
        LocalDateTime now = LocalDateTime.now(clock);
        if (!event.getStartsAt().isAfter(now)) {
            throw new WaitlistException("Bu etkinliğin bilet satışı kapandı.");
        }
        if (!isSoldOut(event)) {
            throw new WaitlistException("Bu etkinlikte boş koltuk var, bekleme listesine gerek yok.");
        }
        return waitlistRepository.findByUserEmailIgnoreCaseAndEventId(email, eventId)
                .orElseGet(() -> waitlistRepository.save(new WaitlistEntry(user(email), event, now)));
    }

    @Transactional
    public void leave(Long eventId, String email) {
        waitlistRepository.findByUserEmailIgnoreCaseAndEventId(email, eventId).ifPresent(waitlistRepository::delete);
    }

    @Transactional(readOnly = true)
    public boolean isWaiting(Long eventId, String email) {
        return waitlistRepository.findByUserEmailIgnoreCaseAndEventId(email, eventId).isPresent();
    }

    @Transactional(readOnly = true)
    public List<WaitlistEntry> mine(String email) {
        return waitlistRepository.findByUserEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    @EventListener
    @Transactional
    public int onSeatReleased(SeatReleasedEvent released) {
        List<WaitlistEntry> entries = waitlistRepository.findByEventIdOrderByCreatedAtAsc(released.eventId());
        if (entries.isEmpty()) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        notificationRepository.saveAll(entries.stream()
                .map(entry -> new Notification(entry.getUser(), entry.getEvent(),
                        entry.getEvent().getTitle() + " etkinliğinde koltuk açıldı, hemen göz at.", now))
                .toList());
        waitlistRepository.deleteAll(entries);
        return entries.size();
    }

    private User user(String email) {
        return userRepository.findByEmailIgnoreCase(email).orElseThrow(() -> new UserNotFoundException(email));
    }
}
