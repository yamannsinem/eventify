package com.eventify.follow;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    Optional<Favorite> findByOwnerEmailIgnoreCaseAndEventId(String email, Long eventId);

    List<Favorite> findByOwnerEmailIgnoreCaseOrderByEventStartsAtAsc(String email);
}
