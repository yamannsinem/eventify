package com.eventify.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizerApplicationRepository extends JpaRepository<OrganizerApplication, Long> {

    List<OrganizerApplication> findByUserEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    boolean existsByUserIdAndStatus(Long userId, ApplicationStatus status);

    List<OrganizerApplication> findAllByOrderByCreatedAtDesc();

    long countByStatus(ApplicationStatus status);
}
