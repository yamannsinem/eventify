package com.eventify.unit;

import com.eventify.user.UserSessions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserSessionsTest {

    @Test
    @DisplayName("Yalnızca seçilen kullanıcının bütün açık oturumları sonlandırılır")
    @Tag("G-07")
    void end_expiresOnlyThatUsersSessions() {
        SessionRegistryImpl registry = new SessionRegistryImpl();
        UserDetails ali = User.withUsername("ali@mail.com").password("x").roles("USER").build();
        UserDetails ayse = User.withUsername("ayse@mail.com").password("x").roles("USER").build();
        registry.registerNewSession("oturum-1", ali);
        registry.registerNewSession("oturum-2", ali);
        registry.registerNewSession("oturum-3", ayse);

        int ended = new UserSessions(registry).end("ALI@mail.com");

        assertEquals(2, ended);
        assertTrue(registry.getSessionInformation("oturum-1").isExpired());
        assertTrue(registry.getSessionInformation("oturum-2").isExpired());
        assertFalse(registry.getSessionInformation("oturum-3").isExpired());
    }
}
