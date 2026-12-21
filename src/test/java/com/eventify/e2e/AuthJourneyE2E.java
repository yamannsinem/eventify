package com.eventify.e2e;

import com.eventify.user.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Kayıt ve giriş uçtan uca testleri (Selenium)")
class AuthJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Kullanıcı kayıt olur, giriş yapar ve adı sağ üstteki menüde görünür")
    void register_thenLogin_showsNameInMenu() {
        open("/register");
        type("fullName", "Ayşe Yılmaz");
        type("email", "ayse@mail.com");
        type("password", "Sifre1234");
        type("confirmPassword", "Sifre1234");
        click("register-button");

        waitFor("register-success");

        type("email", "ayse@mail.com");
        type("password", "Sifre1234");
        click("login-button");

        waitFor("user-menu-toggle");
        assertEquals("Ayşe Yılmaz", menuName());
    }

    @Test
    @DisplayName("Yanlış şifreyle giriş yapılamaz ve hata mesajı görünür")
    void wrongPassword_showsError() {
        createUser("Ayşe Yılmaz", "ayse@mail.com", "Sifre1234", Role.USER);

        login("ayse@mail.com", "Yanlis999");

        assertTrue(textOf("login-error").contains("hatalı"));
    }

    @Test
    @DisplayName("Normal kullanıcı admin paneline girmeye çalışınca 403 sayfası açılır")
    void user_cannotOpenAdminPanel() {
        createUser("Ayşe Yılmaz", "ayse@mail.com", "Sifre1234", Role.USER);
        login("ayse@mail.com", "Sifre1234");
        waitFor("user-menu-toggle");

        open("/admin");

        assertEquals("Erişim engellendi", textOf("forbidden-title"));
        assertTrue(driver.findElements(By.id("menu-admin")).isEmpty());
    }

    @Test
    @DisplayName("Korumalı sayfaya giden kullanıcı girişten sonra o sayfaya döner")
    void protectedPage_returnsAfterLogin() {
        createUser("Ayşe Yılmaz", "ayse@mail.com", "Sifre1234", Role.USER);

        open("/me/profile");
        type("email", "ayse@mail.com");
        type("password", "Sifre1234");
        click("login-button");

        wait.until(ExpectedConditions.urlContains("/me/profile"));
        assertEquals("Ayşe Yılmaz", waitFor("fullName").getDomProperty("value"));
    }
}
