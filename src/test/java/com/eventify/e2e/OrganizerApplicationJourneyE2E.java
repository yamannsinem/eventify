package com.eventify.e2e;

import com.eventify.user.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("E2E organizatör başvurusu akışı")
class OrganizerApplicationJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Müşteri Hesabım'dan başvurur, admin onaylar, müşteri yeniden girince organizatör panelini açar")
    @Tag("F-21")
    void customerApplies_adminApproves_customerOpensOrganizerPanel() {
        createUser("Deniz Kaya", "deniz@mail.com", "Sifre1234", Role.USER);
        createUser("Demo Admin", "admin@eventify.local", "Admin1234", Role.ADMIN);

        login("deniz@mail.com", "Sifre1234");
        click("user-menu-toggle");
        click("menu-account");
        click("setting-organizer-application");
        type("organizationName", "Kıyı Organizasyon");
        type("phone", "0555 123 45 67");
        choose("city", "İzmir");
        type("description", "Ege kıyısında yaz boyunca açık hava konserleri düzenliyoruz.");
        click("application-submit");

        waitFor("application-success");
        assertTrue(textOf("application-list").contains("Değerlendiriliyor"));
        logout();

        login("admin@eventify.local", "Admin1234");
        waitFor("user-menu-toggle");
        open("/admin");
        assertTrue(textOf("applications-badge").contains("1 bekliyor"));
        click("tile-applications");
        Long id = applicationRepository.findAll().get(0).getId();
        click("approve-" + id);
        waitFor("flash-success");
        assertEquals("Onaylandı", textOf("application-status-" + id));
        logout();

        login("deniz@mail.com", "Sifre1234");
        click("user-menu-toggle");
        click("menu-organizer");
        assertEquals("Organizatör paneli", textOf("panel-title"));
    }
}
