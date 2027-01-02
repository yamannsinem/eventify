package com.eventify.integration;

import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Sayfa erişim (yetki) entegrasyon testleri")
class SecurityAccessIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.save(new User("Test Kullanıcı", "test@eventify.local", "hash", Role.USER));
    }

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @ParameterizedTest(name = "{0} -> login")
    @ValueSource(strings = {"/admin", "/organizer", "/me", "/me/profile", "/tickets"})
    @DisplayName("Giriş yapmayan kullanıcı login sayfasına yönlendirilir")
    @Tag("G-02")
    void protectedPages_redirectAnonymousToLogin(String adres) throws Exception {
        mockMvc.perform(get(adres))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @ParameterizedTest(name = "{0} rolü {1} adresinde {2} almalı")
    @CsvFileSource(resources = "/yetki-matrisi.csv", numLinesToSkip = 1)
    @DisplayName("Rol bazlı yetki matrisi: her sayfa giriş yapmamış kişi, müşteri, organizatör ve admin için (src/test/resources/yetki-matrisi.csv)")
    @Tag("G-02")
    void roleMatrix(String rol, String adres, int beklenenDurum) throws Exception {
        MockHttpServletRequestBuilder istek = get(adres);
        if (!rol.equals("ANONIM")) {
            istek = istek.with(user("test@eventify.local").roles(rol));
        }
        mockMvc.perform(istek)
                .andExpect(status().is(beklenenDurum));
    }

    @Test
    @DisplayName("CSRF anahtarı olmadan gönderilen form 403 ile reddedilir, giriş yapmamış kişi de Türkçe 403 sayfasını görür, anahtarla gönderilen kabul edilir")
    @Tag("G-03")
    void postWithoutCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/iletisim")
                        .param("name", "Ayşe Yılmaz").param("email", "ayse@mail.com")
                        .param("subject", "Bilet iadesi").param("message", "Biletimi iade etmek istiyorum."))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/403"));
        mockMvc.perform(get("/403"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Erişim engellendi")));
        mockMvc.perform(post("/me/password").with(user("test@eventify.local").roles("USER"))
                        .param("currentPassword", "Eski1234").param("newPassword", "Yeni5678").param("confirmNewPassword", "Yeni5678"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/iletisim").with(csrf())
                        .param("name", "Ayşe Yılmaz").param("email", "ayse@mail.com")
                        .param("subject", "Bilet iadesi").param("message", "Biletimi iade etmek istiyorum."))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @DisplayName("Her sayfa içerik güvenlik politikası (CSP) ile gelir: yalnızca kendi sitesinden betik, dış siteye form ve çerçeveleme yok")
    @Tag("G-08")
    void pages_carryContentSecurityPolicy() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", containsString("script-src 'self'")))
                .andExpect(header().string("Content-Security-Policy", containsString("frame-ancestors 'none'")))
                .andExpect(header().string("Content-Security-Policy", containsString("form-action 'self'")))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(content().string(not(containsString("<script>"))));
    }
}
