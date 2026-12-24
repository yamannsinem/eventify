package com.eventify.e2e;

import com.eventify.user.Role;
import com.eventify.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Admin uçtan uca testleri (Selenium)")
class AdminJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Admin menüden admin paneline gider")
    @Tag("F-05")
    void admin_opensPanelFromMenu() {
        createUser("Demo Admin", "admin@eventify.local", "Admin1234", Role.ADMIN);
        login("admin@eventify.local", "Admin1234");

        click("user-menu-toggle");
        click("menu-admin");

        assertEquals("Admin paneli", textOf("panel-title"));
    }

    @Test
    @DisplayName("Admin bir kullanıcıyı kilitler, kilitli kullanıcı giriş yapamaz")
    @Tag("F-05")
    @Tag("F-02")
    void admin_locksUser_thenUserCannotLogin() {
        createUser("Demo Admin", "admin@eventify.local", "Admin1234", Role.ADMIN);
        User ali = createUser("Ali Veli", "ali@mail.com", "Sifre1234", Role.USER);

        login("admin@eventify.local", "Admin1234");
        waitFor("user-menu-toggle");
        open("/admin/users");
        click("lock-" + ali.getId());
        waitFor("flash-success");
        logout();

        login("ali@mail.com", "Sifre1234");

        assertTrue(waitFor("login-error").isDisplayed());
    }
}
