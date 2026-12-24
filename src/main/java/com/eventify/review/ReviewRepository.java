package com.eventify.review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByEventIdOrderByCreatedAtDescIdDesc(Long eventId);

    boolean existsByAuthorEmailIgnoreCaseAndEventId(String email, Long eventId);
}
