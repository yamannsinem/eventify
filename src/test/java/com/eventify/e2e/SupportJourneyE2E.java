package com.eventify.e2e;

import com.eventify.user.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("İletişim ve hata sayfası uçtan uca testleri (Selenium)")
class SupportJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Ziyaretçi footer'dan iletişim formuna gider, mesajı admin panelinde görünür")
    @Tag("D-01")
    void visitorMessage_appearsInAdminPanel() {
        open("/");
        click("footer-contact");
        type("name", "Ayşe Yılmaz");
        type("email", "ayse@mail.com");
        type("subject", "Bilet iadesi");
        type("message", "Biletimi iade etmek istiyorum.");
        click("contact-button");
        assertTrue(textOf("contact-success").contains("Mesajın iletildi"));
        assertTrue(driver.findElements(By.id("contact-button")).isEmpty());
        click("new-message");
        waitFor("contact-button");

        createUser("Demo Admin", "admin@eventify.local", "Admin1234", Role.ADMIN);
        login("admin@eventify.local", "Admin1234");
        waitFor("user-menu-toggle");
        open("/admin/messages");

        assertEquals("1", textOf("unread-count"));
        assertTrue(driver.findElement(By.id("messages-table")).getText().contains("Bilet iadesi"));
    }

    @Test
    @DisplayName("Ziyaretçi footer'dan destek sayfasına, oradan KVKK aydınlatma metnine gider")
    @Tag("D-02")
    void visitor_opensSupportPageFromFooter() {
        open("/");
        click("footer-faq");

        assertEquals("Destek", textOf("panel-title"));
        waitFor("sss");
        waitFor("gizlilik");
        waitFor("kosullar");

        click("support-kvkk-link");
        assertEquals("KVKK aydınlatma metni", textOf("panel-title"));
        waitFor("haklar");
        assertTrue(textOf("kvkk-text").contains("6698 sayılı"));
    }

    @Test
    @DisplayName("Giriş yapmış kullanıcı olmayan bir adres açınca Türkçe 404 sayfası görür")
    void unknownPage_showsNotFoundPage() {
        createUser("Ayşe Yılmaz", "ayse@mail.com", "Sifre1234", Role.USER);
        login("ayse@mail.com", "Sifre1234");
        waitFor("user-menu-toggle");

        open("/boyle-bir-sayfa-yok");

        assertEquals("Sayfa bulunamadı", textOf("error-title"));
    }
}
