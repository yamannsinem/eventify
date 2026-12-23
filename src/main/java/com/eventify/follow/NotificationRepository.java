package com.eventify.follow;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(String email);

    List<Notification> findByRecipientEmailIgnoreCaseAndReadFalse(String email);

    long countByRecipientEmailIgnoreCaseAndReadFalse(String email);
}
