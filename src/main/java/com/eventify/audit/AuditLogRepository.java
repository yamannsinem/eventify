package com.eventify.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop200ByOrderByCreatedAtDescIdDesc();

    List<AuditLog> findTop200ByActionOrderByCreatedAtDescIdDesc(AuditAction action);
}
