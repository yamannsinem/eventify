package com.eventify.follow;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long> {

    Optional<WaitlistEntry> findByUserEmailIgnoreCaseAndEventId(String email, Long eventId);

    List<WaitlistEntry> findByEventIdOrderByCreatedAtAsc(Long eventId);

    List<WaitlistEntry> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String email);
}
