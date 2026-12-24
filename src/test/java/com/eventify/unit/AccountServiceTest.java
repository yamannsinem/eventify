package com.eventify.unit;

import com.eventify.user.AccountService;
import com.eventify.user.EmailAlreadyUsedException;
import com.eventify.user.InvalidCurrentPasswordException;
import com.eventify.user.PasswordChangeRequest;
import com.eventify.user.ProfileUpdateRequest;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService birim testleri (profil ve şifre)")
class AccountServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountService accountService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Ayşe Yılmaz", "ayse@mail.com", "ESKI_HASH", Role.USER);
        when(userRepository.findByEmailIgnoreCase("ayse@mail.com")).thenReturn(Optional.of(user));
    }

    @Test
    @DisplayName("F-03: Ad soyad güncellenir")
    @Tag("F-03")
    void updateProfile_changesName() {
        accountService.updateProfile("ayse@mail.com", new ProfileUpdateRequest("Ayşe Kaya", "ayse@mail.com"));

        assertEquals("Ayşe Kaya", user.getFullName());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("BR-10: Başka hesabın e-postasına geçilemez")
    @Tag("F-03")
    void updateProfile_emailTaken_throws() {
        when(userRepository.existsByEmailIgnoreCase("ali@mail.com")).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class,
                () -> accountService.updateProfile("ayse@mail.com", new ProfileUpdateRequest("Ayşe Yılmaz", "ali@mail.com")));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("F-04: Mevcut şifre doğruysa yeni şifre kaydedilir")
    @Tag("F-04")
    void changePassword_valid_savesNewHash() {
        when(passwordEncoder.matches("Eski1234", "ESKI_HASH")).thenReturn(true);
        when(passwordEncoder.encode("Yeni5678")).thenReturn("YENI_HASH");

        accountService.changePassword("ayse@mail.com", new PasswordChangeRequest("Eski1234", "Yeni5678", "Yeni5678"));

        assertEquals("YENI_HASH", user.getPasswordHash());
    }

    @Test
    @DisplayName("F-04: Mevcut şifre yanlışsa şifre değişmez")
    @Tag("F-04")
    void changePassword_wrongCurrent_throws() {
        when(passwordEncoder.matches("Yanlis99", "ESKI_HASH")).thenReturn(false);

        assertThrows(InvalidCurrentPasswordException.class,
                () -> accountService.changePassword("ayse@mail.com", new PasswordChangeRequest("Yanlis99", "Yeni5678", "Yeni5678")));
        assertEquals("ESKI_HASH", user.getPasswordHash());
    }
}
