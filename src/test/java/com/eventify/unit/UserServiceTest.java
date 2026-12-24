package com.eventify.unit;

import com.eventify.user.EmailAlreadyUsedException;
import com.eventify.user.PasswordMismatchException;
import com.eventify.user.RegistrationRequest;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import com.eventify.user.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService birim testleri")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Geçerli kayıt USER rolünde ve hash'lenmiş şifreyle kaydedilir")
    @Tag("F-01")
    @Tag("G-01")
    void register_validRequest_savesUser() {
        RegistrationRequest request = new RegistrationRequest("Ayşe Yılmaz", "ayse@mail.com", "Sifre1234", "Sifre1234");
        when(userRepository.existsByEmailIgnoreCase("ayse@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("Sifre1234")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.register(request);

        assertEquals("ayse@mail.com", saved.getEmail());
        assertEquals("HASH", saved.getPasswordHash());
        assertEquals(Role.USER, saved.getRole());
    }

    @ParameterizedTest(name = "\"{0}\" -> \"{1}\"")
    @CsvSource({
            "'  Ayse@Mail.com  ', ayse@mail.com",
            "AYSE@MAIL.COM, ayse@mail.com",
            "ayse@mail.com, ayse@mail.com"
    })
    @DisplayName("E-posta boşluksuz ve küçük harfli kaydedilir")
    @Tag("F-01")
    void register_normalizesEmail(String girilenEposta, String beklenenEposta) {
        RegistrationRequest request = new RegistrationRequest("Ayşe Yılmaz", girilenEposta, "Sifre1234", "Sifre1234");
        when(userRepository.existsByEmailIgnoreCase(beklenenEposta)).thenReturn(false);
        when(passwordEncoder.encode("Sifre1234")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.register(request);

        assertEquals(beklenenEposta, saved.getEmail());
    }

    @Test
    @DisplayName("BR-10: Aynı e-postayla ikinci hesap açılamaz")
    @Tag("F-01")
    void register_duplicateEmail_throws() {
        RegistrationRequest request = new RegistrationRequest("Ayşe Yılmaz", "ayse@mail.com", "Sifre1234", "Sifre1234");
        when(userRepository.existsByEmailIgnoreCase("ayse@mail.com")).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class, () -> userService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Şifre ve tekrarı eşleşmezse kayıt yapılmaz")
    @Tag("F-01")
    void register_passwordMismatch_throws() {
        RegistrationRequest request = new RegistrationRequest("Ayşe Yılmaz", "ayse@mail.com", "Sifre1234", "Farkli999");

        assertThrows(PasswordMismatchException.class, () -> userService.register(request));
        verify(userRepository, never()).save(any());
    }
}
