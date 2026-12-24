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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Profil ve şifre entegrasyon testleri (F-03, F-04)")
class AccountFlowIT {

    private static final String EMAIL = "ayse@mail.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.save(new User("Ayşe Yılmaz", EMAIL, passwordEncoder.encode("Eski1234"), Role.USER));
    }

    @Test
    @DisplayName("F-03: Ad soyad güncellenir ve veritabanına yazılır")
    @Tag("F-03")
    void updateProfile_changesName() throws Exception {
        mockMvc.perform(post("/me/profile").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("fullName", "Ayşe Kaya")
                        .param("email", EMAIL))
                .andExpect(redirectedUrl("/me/profile"));

        assertEquals("Ayşe Kaya", userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow().getFullName());
    }

    @Test
    @DisplayName("F-04: Mevcut şifre doğruysa şifre değişir")
    @Tag("F-04")
    void changePassword_success() throws Exception {
        mockMvc.perform(post("/me/password").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("currentPassword", "Eski1234")
                        .param("newPassword", "Yeni5678")
                        .param("confirmNewPassword", "Yeni5678"))
                .andExpect(redirectedUrl("/me/password"));

        String hash = userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow().getPasswordHash();
        assertTrue(passwordEncoder.matches("Yeni5678", hash));
    }

    @Test
    @DisplayName("F-04: Mevcut şifre yanlışsa hata gösterilir, şifre değişmez")
    @Tag("F-04")
    void changePassword_wrongCurrentPassword() throws Exception {
        mockMvc.perform(post("/me/password").with(user(EMAIL).roles("USER")).with(csrf())
                        .param("currentPassword", "Yanlis999")
                        .param("newPassword", "Yeni5678")
                        .param("confirmNewPassword", "Yeni5678"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("passwordForm", "currentPassword"));

        String hash = userRepository.findByEmailIgnoreCase(EMAIL).orElseThrow().getPasswordHash();
        assertTrue(passwordEncoder.matches("Eski1234", hash));
    }
}
