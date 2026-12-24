package com.eventify.unit;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import com.eventify.user.AdminUserService;
import com.eventify.user.Role;
import com.eventify.user.SelfModificationException;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminUserService birim testleri (F-05)")
class AdminUserServiceTest {

    private static final String ADMIN_EMAIL = "admin@eventify.local";

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AdminUserService adminUserService;

    @Test
    @DisplayName("Admin başka bir kullanıcının rolünü değiştirebilir ve işlem kayda geçer")
    @Tag("F-05")
    @Tag("F-25")
    void changeRole_otherUser_updatesRole() {
        User ali = new User("Ali", "ali@mail.com", "HASH", Role.USER);
        when(userRepository.findById(5L)).thenReturn(Optional.of(ali));
        when(userRepository.save(ali)).thenReturn(ali);

        adminUserService.changeRole(5L, Role.ORGANIZER, ADMIN_EMAIL);

        assertEquals(Role.ORGANIZER, ali.getRole());
        verify(auditService).record(ADMIN_EMAIL, AuditAction.ROLE_CHANGED, "ali@mail.com: USER → ORGANIZER");
    }

    @Test
    @DisplayName("Admin başka bir kullanıcıyı kilitleyebilir")
    @Tag("F-05")
    void setLocked_otherUser_locksAccount() {
        User ali = new User("Ali", "ali@mail.com", "HASH", Role.USER);
        when(userRepository.findById(5L)).thenReturn(Optional.of(ali));
        when(userRepository.save(ali)).thenReturn(ali);

        adminUserService.setLocked(5L, true, ADMIN_EMAIL);

        assertTrue(ali.isLocked());
    }

    @Test
    @DisplayName("BR-11: Admin kendi rolünü değiştiremez")
    @Tag("F-05")
    void changeRole_self_throws() {
        User admin = new User("Admin", ADMIN_EMAIL, "HASH", Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(SelfModificationException.class, () -> adminUserService.changeRole(1L, Role.USER, ADMIN_EMAIL));
        verify(userRepository, never()).save(any());
    }
}
