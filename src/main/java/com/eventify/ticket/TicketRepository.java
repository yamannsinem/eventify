package com.eventify.ticket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByEventIdAndStatusIn(Long eventId, Collection<TicketStatus> statuses);

    List<Ticket> findByEventIdAndStatus(Long eventId, TicketStatus status);

    List<Ticket> findByEventIdAndOwnerEmailIgnoreCaseAndStatus(Long eventId, String email, TicketStatus status);

    List<Ticket> findByOwnerEmailIgnoreCaseAndStatusInOrderByEventStartsAtAsc(String email, Collection<TicketStatus> statuses);

    List<Ticket> findByStatusAndHeldUntilBefore(TicketStatus status, LocalDateTime time);

    boolean existsByEventId(Long eventId);

    boolean existsByEventIdAndOwnerEmailIgnoreCaseAndStatus(Long eventId, String email, TicketStatus status);
}
