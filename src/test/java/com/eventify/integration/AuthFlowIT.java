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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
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
    @DisplayName("BR-10: Kayıtlı e-postayla kayıt olunamaz, formda hata gösterilir")
    @Tag("F-01")
    void register_duplicateEmail_showsError() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Başka Ayşe")
                        .param("email", "ayse@mail.com")
                        .param("password", "Sifre1234")
                        .param("confirmPassword", "Sifre1234"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "email"));
    }

    @Test
    @DisplayName("F-02: Doğru şifreyle giriş yapılır ve ana sayfaya dönülür")
    @Tag("F-02")
    void login_correctPassword() throws Exception {
        mockMvc.perform(formLogin("/login").userParameter("email").user("ayse@mail.com").password("Sifre1234"))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withRoles("USER"));
    }

    @Test
    @DisplayName("F-02: Yanlış şifreyle giriş yapılamaz")
    @Tag("F-02")
    void login_wrongPassword() throws Exception {
        mockMvc.perform(formLogin("/login").userParameter("email").user("ayse@mail.com").password("Yanlis999"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    @DisplayName("BR-09: Kilitli hesap doğru şifreyle bile giriş yapamaz")
    @Tag("F-02")
    void login_lockedAccount() throws Exception {
        User ayse = userRepository.findByEmailIgnoreCase("ayse@mail.com").orElseThrow();
        ayse.setLocked(true);
        userRepository.save(ayse);

        mockMvc.perform(formLogin("/login").userParameter("email").user("ayse@mail.com").password("Sifre1234"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }
}
