package com.eventify.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Üst menü entegrasyon testleri")
class NavigationMenuIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Giriş yapmayan kullanıcı menüde Giriş yap ve Kayıt ol görür")
    void anonymousUser_seesLoginLinks() throws Exception {
        String html = mockMvc.perform(get("/")).andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("id=\"nav-login\""));
        assertFalse(html.contains("id=\"user-menu\""));
    }

    @ParameterizedTest(name = "{0}: admin linki={1}, organizatör linki={2}")
    @CsvSource({
            "ADMIN, true, false",
            "ORGANIZER, false, true",
            "USER, false, false"
    })
    @DisplayName("Kullanıcı menüsündeki panel linkleri role göre değişir")
    void userMenu_showsLinksByRole(String rol, boolean adminLinki, boolean organizatorLinki) throws Exception {
        String html = mockMvc.perform(get("/").with(user("test@eventify.local").roles(rol)))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("id=\"user-menu\""));
        assertEquals(adminLinki, html.contains("id=\"menu-admin\""));
        assertEquals(organizatorLinki, html.contains("id=\"menu-organizer\""));
    }
}
