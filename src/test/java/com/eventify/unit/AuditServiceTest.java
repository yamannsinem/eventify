package com.eventify.unit;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditLog;
import com.eventify.audit.AuditLogRepository;
import com.eventify.audit.AuditService;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuditService birim testleri")
class AuditServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 22, 12, 0);
    private static final String ADMIN = "admin@eventify.local";

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private UserRepository userRepository;

    private AuditService auditService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        auditService = new AuditService(auditLogRepository, userRepository, clock);
    }

    @Test
    @DisplayName("İşlem kaydı admini, işlemi, ayrıntıyı ve zamanı saklar")
    @Tag("F-25")
    void record_savesActorActionAndTime() {
        User admin = new User("Admin", ADMIN, "hash", Role.ADMIN);
        when(userRepository.findByEmailIgnoreCase(ADMIN)).thenReturn(Optional.of(admin));

        auditService.record(ADMIN, AuditAction.USER_LOCKED, "ali@mail.com");

        ArgumentCaptor<AuditLog> log = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(log.capture());
        assertEquals(admin, log.getValue().getActor());
        assertEquals(AuditAction.USER_LOCKED, log.getValue().getAction());
        assertEquals("ali@mail.com", log.getValue().getDetail());
        assertEquals(NOW, log.getValue().getCreatedAt());
    }

    @Test
    @DisplayName("Sistemde olmayan kullanıcı adına kayıt yazılmaz")
    @Tag("F-25")
    void record_unknownActor_isIgnored() {
        when(userRepository.findByEmailIgnoreCase("yok@eventify.local")).thenReturn(Optional.empty());

        auditService.record("yok@eventify.local", AuditAction.EVENT_DELETED, "Hamlet");

        verify(auditLogRepository, never()).save(any());
    }

    @Test
    @DisplayName("İşlem türü seçilirse yalnızca o türdeki kayıtlar listelenir")
    @Tag("F-25")
    void latest_filtersByAction() {
        when(auditLogRepository.findTop200ByOrderByCreatedAtDescIdDesc()).thenReturn(List.of());
        when(auditLogRepository.findTop200ByActionOrderByCreatedAtDescIdDesc(AuditAction.COUPON_CREATED)).thenReturn(List.of());

        auditService.latest(null);
        auditService.latest(AuditAction.COUPON_CREATED);

        verify(auditLogRepository).findTop200ByOrderByCreatedAtDescIdDesc();
        verify(auditLogRepository).findTop200ByActionOrderByCreatedAtDescIdDesc(AuditAction.COUPON_CREATED);
    }

    @Test
    @DisplayName("300 karakterden uzun ayrıntı kısaltılarak saklanır")
    @Tag("F-25")
    void auditLog_truncatesLongDetail() {
        User admin = new User("Admin", ADMIN, "hash", Role.ADMIN);

        AuditLog log = new AuditLog(admin, AuditAction.CATEGORY_CREATED, "x".repeat(350), NOW);

        assertEquals(300, log.getDetail().length());
    }
}
