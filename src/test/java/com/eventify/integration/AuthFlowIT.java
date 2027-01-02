package com.eventify.integration;

import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Kayıt ve giriş entegrasyon testleri (F-01, F-02)")
class AuthFlowIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.save(new User("Ayşe Yılmaz", "ayse@mail.com", passwordEncoder.encode("Sifre1234"), Role.USER));
    }

    @Test
    @DisplayName("F-01: KVKK onayı olmadan kayıt yapılmaz ve şifre uyuşmazlığı da aynı anda gösterilir, onaylı kayıt login sayfasına yönlendirir, şifre hash'li saklanır")
    @Tag("F-01")
    @Tag("G-01")
    void register_success() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Mehmet Demir")
                        .param("email", "mehmet@mail.com")
                        .param("password", "Sifre1234")
                        .param("confirmPassword", "Sifre9999"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("KVKK aydınlatma metnini okuduğunu onaylamalısın")))
                .andExpect(content().string(containsString("Şifreler eşleşmiyor")));
        assertTrue(userRepository.findByEmailIgnoreCase("mehmet@mail.com").isEmpty());

        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Mehmet Demir")
                        .param("email", "mehmet@mail.com")
                        .param("password", "Sifre1234")
                        .param("confirmPassword", "Sifre1234")
                        .param("kvkkAccepted", "true"))
                .andExpect(redirectedUrl("/login?registered"));

        User saved = userRepository.findByEmailIgnoreCase("mehmet@mail.com").orElseThrow();
        assertTrue(passwordEncoder.matches("Sifre1234", saved.getPasswordHash()));
    }

    @Test
    @DisplayName("Kilitli hesap doğru şifreyle bile giriş yapamaz")
    @Tag("F-02")
    void login_lockedAccount() throws Exception {
        User ayse = userRepository.findByEmailIgnoreCase("ayse@mail.com").orElseThrow();
        ayse.setLocked(true);
        userRepository.save(ayse);

        mockMvc.perform(formLogin("/login").userParameter("email").user("ayse@mail.com").password("Sifre1234"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    @DisplayName("Aynı e-postayla 5 hatalı girişten sonra doğru şifre de 15 dakika kabul edilmez")
    @Tag("G-06")
    void fiveFailedLogins_blockTheEmail() throws Exception {
        userRepository.save(new User("Deneme Kullanıcı", "deneme@mail.com", passwordEncoder.encode("Sifre1234"), Role.USER));

        for (int attempt = 1; attempt <= 5; attempt++) {
            mockMvc.perform(formLogin("/login").userParameter("email").user("deneme@mail.com").password("Yanlis" + attempt))
                    .andExpect(redirectedUrl("/login?error"));
        }

        mockMvc.perform(formLogin("/login").userParameter("email").user("deneme@mail.com").password("Sifre1234"))
                .andExpect(redirectedUrl("/login?blocked"))
                .andExpect(unauthenticated());
        mockMvc.perform(formLogin("/login").userParameter("email").user("ayse@mail.com").password("Sifre1234"))
                .andExpect(authenticated().withUsername("ayse@mail.com"));
    }

    @ParameterizedTest(name = "{0} / tekrar {1}: {2}")
    @CsvSource({
            "ayse@mail.com, Sifre1234, Bu e-posta adresi zaten kullanılıyor",
            "AYSE@MAIL.COM, Sifre1234, Bu e-posta adresi zaten kullanılıyor",
            "yeni@mail.com, Sifre9999, Şifreler eşleşmiyor"
    })
    @DisplayName("Kayıtlı e-postayla ya da eşleşmeyen şifre tekrarıyla kayıt yapılmaz, hata formda gösterilir")
    @Tag("F-01")
    void register_duplicateEmailOrMismatch_isRejected(String email, String confirm, String message) throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Yeni Kullanıcı")
                        .param("email", email)
                        .param("password", "Sifre1234")
                        .param("confirmPassword", confirm)
                        .param("kvkkAccepted", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(message)));
        assertEquals(1, userRepository.count());
    }
}
