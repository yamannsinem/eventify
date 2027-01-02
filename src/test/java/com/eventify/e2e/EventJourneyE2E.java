package com.eventify.e2e;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.Venue;
import com.eventify.user.Role;
import com.eventify.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.Select;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Etkinlik modülü uçtan uca testleri (Selenium)")
class EventJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Ziyaretçi ana sayfadan etkinlik arar, sonuçtan detay sayfasını açar")
    @Tag("F-06")
    @Tag("F-07")
    void visitor_searchesEvent_andOpensDetail() {
        User organizer = createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Category festival = categoryRepository.save(new Category("Festival", "kategori-festival.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 8, 16));
        Event hamlet = eventRepository.save(new Event("Hamlet", "Klasik bir oyun.", tiyatro, kent, gar, organizer,
                LocalDateTime.now().plusDays(3), 320));
        eventRepository.save(new Event("Kış Festivali", null, festival, kent, gar, organizer,
                LocalDateTime.now().plusDays(6), 600));

        open("/");
        type("hero-search-input", "hamlet");
        click("hero-search-button");

        assertEquals("1", textOf("result-count"));
        assertFalse(driver.findElement(By.id("filter-from")).isDisplayed());
        choose("filter-when", "Tarih aralığı seç");
        assertTrue(waitFor("filter-from").isDisplayed());
        click("event-link-" + hamlet.getId());

        assertEquals("Hamlet", textOf("event-title"));
        assertEquals("Gar Sahnesi", textOf("event-venue"));
        assertEquals("Kent Tiyatrosu", textOf("artist-link"));
    }

    @Test
    @DisplayName("Organizatör panelden yeni etkinlik oluşturur, etkinlik sitede listelenir")
    @Tag("F-08")
    void organizer_createsEvent_andItIsListed() {
        createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        categoryRepository.save(new Category("Konser", "kategori-konser.jpg"));
        artistRepository.save(new Artist("Deniz Aksoy", null));
        venueRepository.save(new Venue("Liman Sahnesi", "İzmir", 10, 20));

        login("ayse@eventify.local", "Sifre1234");
        click("user-menu-toggle");
        click("menu-organizer");
        click("tile-events");
        click("new-event-button");

        type("title", "Selenium Gecesi");
        new Select(waitFor("categoryId")).selectByVisibleText("Konser");
        new Select(waitFor("artistId")).selectByVisibleText("Deniz Aksoy");
        new Select(waitFor("venueId")).selectByIndex(1);
        String date = LocalDateTime.now().plusDays(10).withHour(20).withMinute(0)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", waitFor("startsAt"), date);
        type("price", "250");
        click("save-event-button");

        assertTrue(textOf("flash-success").contains("Selenium Gecesi"));

        open("/events?q=selenium");
        assertEquals("1", textOf("result-count"));
        assertTrue(textOf("event-results").contains("Liman Sahnesi"));
    }
}
