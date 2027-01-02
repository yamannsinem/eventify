package com.eventify.e2e;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.Venue;
import com.eventify.ticket.Ticket;
import com.eventify.user.Role;
import com.eventify.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Takip ve bildirim uçtan uca testleri (Selenium)")
class FollowJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Ziyaretçi giriş yapıp sanatçıyı takip eder, yeni etkinlik açılınca zilden bildirimi açar")
    @Tag("F-16")
    @Tag("F-18")
    void customer_followsArtist_andOpensNotification() {
        createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);
        categoryRepository.save(new Category("Konser", "kategori-konser.jpg"));
        Artist artist = artistRepository.save(new Artist("Gri Kuşlar", null));
        venueRepository.save(new Venue("Karadeniz Arena", "Trabzon", 10, 20));

        open("/artists/" + artist.getId());
        click("login-to-follow");
        type("email", "can@eventify.local");
        type("password", "Sifre1234");
        click("login-button");
        click("follow-artist");
        assertTrue(textOf("flash-info").contains("Gri Kuşlar takip ediliyor"));
        assertEquals("1 takipçi", textOf("follower-count"));
        logout();

        login("ayse@eventify.local", "Sifre1234");
        waitFor("user-menu-toggle");
        open("/organizer/events/new");
        type("title", "Trabzon Rock Gecesi");
        new Select(waitFor("categoryId")).selectByVisibleText("Konser");
        new Select(waitFor("artistId")).selectByVisibleText("Gri Kuşlar");
        new Select(waitFor("venueId")).selectByIndex(1);
        String date = LocalDateTime.now().plusDays(10).withHour(21).withMinute(0)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", waitFor("startsAt"), date);
        type("price", "400");
        click("save-event-button");
        assertTrue(textOf("flash-success").contains("1 takipçiye bildirim gönderildi"));
        logout();

        login("can@eventify.local", "Sifre1234");
        assertEquals("1", textOf("bell-count"));
        click("nav-bell");
        assertEquals("1", textOf("unread-count"));
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#notification-list .notification"))).click();

        assertEquals("Trabzon Rock Gecesi", textOf("event-title"));
        assertTrue(driver.findElements(By.id("bell-count")).isEmpty());
    }

    @Test
    @DisplayName("Müşteri etkinliği favoriye ekler, Favorilerim sayfasında görür ve oradan çıkarır")
    @Tag("F-19")
    void customer_addsAndRemovesFavorite() {
        Event event = createEvent("Kuğu Gölü");
        createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);

        loginAsCustomer();
        open("/events/" + event.getId());
        click("favorite-button");
        assertTrue(textOf("flash-info").contains("favorilerine eklendi"));
        assertEquals("♥ Favorilerde", textOf("favorite-button"));

        click("user-menu-toggle");
        click("menu-favorites");
        assertEquals("1", textOf("favorite-count"));
        click("remove-favorite-" + event.getId());

        assertTrue(textOf("flash-info").contains("favorilerinden çıkarıldı"));
        waitFor("no-favorites");
    }

    @Test
    @DisplayName("Müşteri kategoriyi takip eder, ana sayfada ve Senin için sayfasında o kategorinin etkinliklerini görür")
    @Tag("F-17")
    @Tag("F-20")
    void customer_followsCategory_andSeesFeed() {
        createEvent("Hamlet");
        createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);

        loginAsCustomer();
        open("/events?category=Tiyatro");
        click("follow-category");
        assertTrue(textOf("flash-info").contains("Tiyatro kategorisi takip ediliyor"));
        waitFor("unfollow-category");

        open("/");
        assertTrue(textOf("senin-icin").contains("Hamlet"));
        click("user-menu-toggle");
        click("menu-for-you");
        assertEquals("1", textOf("feed-count"));

        click("user-menu-toggle");
        click("menu-following");
        assertTrue(textOf("followed-categories").contains("Tiyatro"));
    }

    @Test
    @DisplayName("Müşteri tükenen etkinlikte bekleme listesine girer, başka müşteri biletini iptal edince bildirimle haber alır")
    @Tag("F-23")
    void customer_joinsWaitlist_andIsNotifiedWhenSeatOpens() {
        User organizer = createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);
        User ali = createUser("Ali Demir", "ali@eventify.local", "Sifre1234", Role.USER);
        Category standup = categoryRepository.save(new Category("Stand-up", "kategori-standup.jpg"));
        Artist artist = artistRepository.save(new Artist("Kulis Ekibi", null));
        Venue kulis = venueRepository.save(new Venue("Kulis Sahne", "İstanbul", 1, 2));
        Event event = eventRepository.save(new Event("Kulis Gecesi", null, standup, artist, kulis, organizer,
                LocalDateTime.now().plusDays(6), 900));
        Ticket first = new Ticket(event, ali, "A1", LocalDateTime.now(), LocalDateTime.now());
        Ticket second = new Ticket(event, ali, "A2", LocalDateTime.now(), LocalDateTime.now());
        first.markPaid("EVT-E2EBEK01", LocalDateTime.now());
        second.markPaid("EVT-E2EBEK02", LocalDateTime.now());
        ticketRepository.saveAll(List.of(first, second));

        login("can@eventify.local", "Sifre1234");
        waitFor("user-menu-toggle");
        open("/events/" + event.getId());
        waitFor("sold-out");
        click("waitlist-join");
        assertTrue(textOf("flash-info").contains("Bekleme listesine eklendin"));
        waitFor("waitlist-status");
        click("user-menu-toggle");
        click("menu-following");
        assertTrue(textOf("waitlist").contains("Kulis Gecesi"));
        logout();

        login("ali@eventify.local", "Sifre1234");
        click("user-menu-toggle");
        click("menu-tickets");
        click("cancel-" + first.getId());
        waitFor("flash-success");
        logout();

        login("can@eventify.local", "Sifre1234");
        assertEquals("1", textOf("bell-count"));
        click("nav-bell");
        assertTrue(textOf("notification-list").contains("Kulis Gecesi etkinliğinde koltuk açıldı"));
    }

    private void loginAsCustomer() {
        login("can@eventify.local", "Sifre1234");
        waitFor("user-menu-toggle");
    }

    private Event createEvent(String title) {
        User organizer = createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 5, 10));
        return eventRepository.save(new Event(title, null, tiyatro, kent, gar, organizer,
                LocalDateTime.now().plusDays(5), 300));
    }
}
