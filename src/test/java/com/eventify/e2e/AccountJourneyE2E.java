package com.eventify.e2e;

import com.eventify.user.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Hesap uçtan uca testleri (Selenium)")
class AccountJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Müşteri Hesabım sayfasından şifresini değiştirir ve yeni şifresiyle giriş yapar")
    @Tag("F-04")
    void customer_changesPassword_andLogsInWithNewOne() {
        createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);

        login("can@eventify.local", "Sifre1234");
        click("user-menu-toggle");
        click("menu-account");
        assertEquals("Müşteri", textOf("setting-role"));
        click("setting-password");
        type("currentPassword", "Sifre1234");
        type("newPassword", "YeniSifre5678");
        type("confirmNewPassword", "YeniSifre5678");
        click("password-save");
        assertTrue(textOf("password-success").contains("değiştirildi"));
        logout();

        login("can@eventify.local", "YeniSifre5678");
        waitFor("user-menu-toggle");
        assertEquals("Can Müşteri", menuName());
    }

    @Test
    @DisplayName("Müşteri Profilim sayfasından fotoğraf yükler ve telefonunu ekler, fotoğraf menüde görünür")
    @Tag("F-22")
    void customer_uploadsPhoto_andAddsPhone() {
        createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);
        login("can@eventify.local", "Sifre1234");
        click("user-menu-toggle");
        click("menu-account");
        assertTrue(textOf("setting-photo").contains("Yok"));
        click("setting-photo");

        waitFor("avatar-initial");
        driver.findElement(By.id("photo")).sendKeys(Path.of("src/test/resources/test-avatar.png").toAbsolutePath().toString());
        click("avatar-upload");
        assertTrue(textOf("profile-success").contains("Profil fotoğrafın güncellendi"));
        assertTrue(waitFor("nav-avatar").isDisplayed());
        waitFor("avatar-preview");

        type("phone", "0555 123 45 67");
        click("profile-save");
        assertTrue(textOf("profile-success").contains("güncellendi"));

        click("user-menu-toggle");
        click("menu-account");
        assertTrue(textOf("setting-phone").contains("0555 123 45 67"));
        assertTrue(textOf("setting-photo").contains("Yüklendi"));
    }
}
