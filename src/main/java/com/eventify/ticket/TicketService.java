package com.eventify.ticket;

import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.NotFoundException;
import com.eventify.event.Venue;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class TicketService {

    public static final int MAX_SEATS = 4;
    public static final int HOLD_MINUTES = 10;

    private static final List<TicketStatus> ACTIVE = List.of(TicketStatus.HELD, TicketStatus.PAID);
    private static final Pattern SEAT = Pattern.compile("([A-Z])(\\d{1,2})");

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final Clock clock;
    private final ApplicationEventPublisher eventPublisher;

    public TicketService(TicketRepository ticketRepository, EventRepository eventRepository,
                         UserRepository userRepository, Clock clock, ApplicationEventPublisher eventPublisher) {
        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.clock = clock;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Set<String> takenSeats(Long eventId) {
        releaseExpiredHolds();
        return ticketRepository.findByEventIdAndStatusIn(eventId, ACTIVE).stream()
                .map(Ticket::getSeatLabel)
                .collect(Collectors.toSet());
    }

    @Transactional
    public List<Ticket> holdSeats(Long eventId, List<String> seats, String email) {
        LocalDateTime now = now();
        List<String> selected = seats == null ? List.of() : seats.stream().map(String::trim).distinct().toList();
        if (selected.isEmpty()) {
            throw new TicketException("En az bir koltuk seçmelisin.");
        }
        if (selected.size() > MAX_SEATS) {
            throw new TicketException("Tek seferde en fazla " + MAX_SEATS + " koltuk seçebilirsin.");
        }

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Etkinlik bulunamadı"));
        if (!event.getStartsAt().isAfter(now)) {
            throw new TicketException("Bu etkinliğin bilet satışı kapandı.");
        }
        for (String seat : selected) {
            if (!existsInVenue(event.getVenue(), seat)) {
                throw new TicketException(seat + " numaralı koltuk bu salonda yok.");
            }
        }
        User owner = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Kullanıcı bulunamadı"));

        ticketRepository.deleteAll(ticketRepository.findByEventIdAndOwnerEmailIgnoreCaseAndStatus(eventId, email, TicketStatus.HELD));
        ticketRepository.flush();

        Set<String> taken = takenSeats(eventId);
        for (String seat : selected) {
            if (taken.contains(seat)) {
                throw new TicketException(seat + " numaralı koltuk dolu, başka bir koltuk seç.");
            }
        }

        LocalDateTime heldUntil = now.plusMinutes(HOLD_MINUTES);
        List<Ticket> tickets = selected.stream()
                .map(seat -> new Ticket(event, owner, seat, now, heldUntil))
                .toList();
        try {
            return ticketRepository.saveAllAndFlush(tickets);
        } catch (DataIntegrityViolationException e) {
            throw new TicketException("Seçtiğin koltuk az önce başkası tarafından alındı, tekrar dene.");
        }
    }

    @Transactional
    public List<Ticket> heldTickets(Long eventId, String email) {
        releaseExpiredHolds();
        return ticketRepository.findByEventIdAndOwnerEmailIgnoreCaseAndStatus(eventId, email, TicketStatus.HELD);
    }

    @Transactional
    public List<Ticket> pay(Long eventId, String email) {
        List<Ticket> held = heldTickets(eventId, email);
        if (held.isEmpty()) {
            throw new TicketException("Koltuk ayırma süren doldu, koltukları yeniden seçmelisin.");
        }
        LocalDateTime now = now();
        held.forEach(ticket -> ticket.markPaid(newCode(), now));
        return ticketRepository.saveAll(held);
    }

    @Transactional
    public void releaseHolds(Long eventId, String email) {
        ticketRepository.deleteAll(ticketRepository.findByEventIdAndOwnerEmailIgnoreCaseAndStatus(eventId, email, TicketStatus.HELD));
    }

    @Transactional
    public Ticket cancel(Long ticketId, String email) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Bilet bulunamadı"));
        if (!ticket.getOwner().getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Bu bilet sana ait değil");
        }
        if (ticket.getStatus() != TicketStatus.PAID) {
            throw new TicketException("Bu bilet zaten iptal edilmiş.");
        }
        if (!ticket.canBeCancelledAt(now())) {
            throw new TicketException("Etkinliğe 24 saatten az kaldığı için bilet iptal edilemez.");
        }
        ticket.cancel(now());
        Ticket cancelled = ticketRepository.save(ticket);
        eventPublisher.publishEvent(new SeatReleasedEvent(ticket.getEvent().getId()));
        return cancelled;
    }

    @Transactional(readOnly = true)
    public List<Ticket> myTickets(String email) {
        return ticketRepository.findByOwnerEmailIgnoreCaseAndStatusInOrderByEventStartsAtAsc(
                email, List.of(TicketStatus.PAID, TicketStatus.CANCELLED));
    }

    @Transactional(readOnly = true)
    public List<SalesRow> salesReport(String email, boolean admin) {
        List<Event> events = admin
                ? eventRepository.findAllByOrderByStartsAtAsc()
                : eventRepository.findByOrganizerEmailIgnoreCaseOrderByStartsAtAsc(email);
        return events.stream()
                .map(event -> {
                    List<Ticket> paid = ticketRepository.findByEventIdAndStatus(event.getId(), TicketStatus.PAID);
                    int revenue = paid.stream().mapToInt(Ticket::getPrice).sum();
                    return new SalesRow(event, paid.size(), event.getVenue().getCapacity(), revenue);
                })
                .toList();
    }

    public LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    private void releaseExpiredHolds() {
        List<Ticket> expired = ticketRepository.findByStatusAndHeldUntilBefore(TicketStatus.HELD, now());
        if (!expired.isEmpty()) {
            ticketRepository.deleteAll(expired);
            ticketRepository.flush();
        }
    }

    private static boolean existsInVenue(Venue venue, String seat) {
        Matcher matcher = SEAT.matcher(seat);
        if (!matcher.matches()) {
            return false;
        }
        int row = matcher.group(1).charAt(0) - 'A';
        int number = Integer.parseInt(matcher.group(2));
        return row < venue.getRowCount() && number >= 1 && number <= venue.getSeatsPerRow();
    }

    private static String newCode() {
        return "EVT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
