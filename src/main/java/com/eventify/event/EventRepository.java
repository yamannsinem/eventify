package com.eventify.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    List<Event> findByStartsAtAfterOrderByStartsAtAsc(LocalDateTime time);

    List<Event> findByArtistIdAndStartsAtAfterOrderByStartsAtAsc(Long artistId, LocalDateTime time);

    List<Event> findByOrganizerEmailIgnoreCaseOrderByStartsAtAsc(String email);

    List<Event> findAllByOrderByStartsAtAsc();

    boolean existsByCategoryId(Long categoryId);

    Optional<Event> findFirstByTitleIgnoreCase(String title);
}
