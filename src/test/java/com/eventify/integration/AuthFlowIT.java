package com.eventify.integration;

import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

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
    @DisplayName("F-01: Başarılı kayıt sonrası login sayfasına yönlendirilir, şifre hash'li saklanır")
    @Tag("F-01")
    @Tag("G-01")
    void register_success() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Mehmet Demir")
                        .param("email", "mehmet@mail.com")
                        .param("password", "Sifre1234")
                        .param("confirmPassword", "Sifre1234"))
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
}
