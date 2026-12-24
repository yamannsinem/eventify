package com.eventify.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Sayfa erişim (yetki) entegrasyon testleri")
class SecurityAccessIT {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest(name = "{0} herkese açık")
    @ValueSource(strings = {"/", "/login", "/register", "/destek", "/iletisim", "/events"})
    @DisplayName("Herkese açık sayfalar giriş yapmadan açılır")
    @Tag("G-02")
    void publicPages_areOpen(String adres) throws Exception {
        mockMvc.perform(get(adres))
                .andExpect(status().isOk());
    }

    @ParameterizedTest(name = "{0} -> login")
    @ValueSource(strings = {"/admin", "/organizer", "/me", "/me/profile", "/tickets", "/orders"})
    @DisplayName("Giriş yapmayan kullanıcı login sayfasına yönlendirilir")
    @Tag("G-02")
    void protectedPages_redirectAnonymousToLogin(String adres) throws Exception {
        mockMvc.perform(get(adres))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @ParameterizedTest(name = "{0} rolü {1} adresinde {2} almalı")
    @CsvFileSource(resources = "/yetki-matrisi.csv", numLinesToSkip = 1)
    @DisplayName("Rol bazlı yetki matrisi (src/test/resources/yetki-matrisi.csv)")
    @Tag("G-02")
    void roleMatrix(String rol, String adres, int beklenenDurum) throws Exception {
        mockMvc.perform(get(adres).with(user("test@eventify.local").roles(rol)))
                .andExpect(status().is(beklenenDurum));
    }
}
