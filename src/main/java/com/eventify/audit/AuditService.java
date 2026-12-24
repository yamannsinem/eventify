package com.eventify.audit;

import com.eventify.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public AuditService(AuditLogRepository auditLogRepository, UserRepository userRepository, Clock clock) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional
    public void record(String actorEmail, AuditAction action, String detail) {
        userRepository.findByEmailIgnoreCase(actorEmail)
                .ifPresent(actor -> auditLogRepository.save(
                        new AuditLog(actor, action, detail, LocalDateTime.now(clock))));
    }

    @Transactional(readOnly = true)
    public List<AuditLog> latest(AuditAction action) {
        return action == null
                ? auditLogRepository.findTop200ByOrderByCreatedAtDescIdDesc()
                : auditLogRepository.findTop200ByActionOrderByCreatedAtDescIdDesc(action);
    }
}
