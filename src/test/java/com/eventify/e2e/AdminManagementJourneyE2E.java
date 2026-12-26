package com.eventify.e2e;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.Venue;
import com.eventify.order.Coupon;
import com.eventify.ticket.Ticket;
import com.eventify.user.Role;
import com.eventify.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Admin yönetim sayfaları uçtan uca testleri (Selenium)")
class AdminManagementJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Admin kupon oluşturur, kapatır ve işlem kaydını türüne göre süzer")
    @Tag("F-21")
    @Tag("F-25")
    void admin_createsAndClosesCoupon_thenFiltersLog() {
        createUser("Demo Admin", "admin@eventify.local", "Admin1234", Role.ADMIN);

        login("admin@eventify.local", "Admin1234");
        click("user-menu-toggle");
        click("menu-admin");
        click("tile-coupons");
        type("code", "yilbasi30");
        type("discountPercent", "30");
        type("maxUses", "50");
        click("save-coupon-button");
        assertTrue(textOf("flash-success").contains("YILBASI30"));

        Coupon coupon = couponRepository.findByCode("YILBASI30").orElseThrow();
        assertEquals("Geçerli", textOf("coupon-status-" + coupon.getId()));
        click("deactivate-coupon-" + coupon.getId());
        assertEquals("Kapalı", textOf("coupon-status-" + coupon.getId()));

        click("user-menu-toggle");
        click("menu-logs");
        assertEquals("2", textOf("log-count"));
        new Select(waitFor("action-filter")).selectByVisibleText("Kupon kapatıldı");
        click("filter-button");
        assertEquals("1", textOf("log-count"));
        assertTrue(textOf("logs-table").contains("YILBASI30"));
        assertFalse(textOf("logs-table").contains("Kupon oluşturuldu"));
    }

    @Test
    @DisplayName("Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür")
    @Tag("F-09")
    @Tag("F-08")
    @Tag("F-15")
    void admin_managesCategoriesEventsAndSales() {
        createUser("Demo Admin", "admin@eventify.local", "Admin1234", Role.ADMIN);
        User organizer = createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        User customer = createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 5, 10));
        LocalDateTime now = LocalDateTime.now();
        Event sold = eventRepository.save(new Event("Hamlet", null, tiyatro, kent, gar, organizer, now.plusDays(5), 300));
        Event empty = eventRepository.save(new Event("Cimri", null, tiyatro, kent, gar, organizer, now.plusDays(9), 250));
        Ticket ticket = new Ticket(sold, customer, "A1", now, now.plusMinutes(10));
        ticket.markPaid("EVT-RAPOR", now);
        ticketRepository.save(ticket);

        login("admin@eventify.local", "Admin1234");
        click("user-menu-toggle");
        click("menu-admin");
        click("tile-categories");
        type("name", "Opera");
        click("save-category-button");
        assertTrue(textOf("flash-success").contains("Opera"));
        assertTrue(textOf("categories-table").contains("Opera"));

        click("user-menu-toggle");
        click("menu-all-events");
        click("delete-" + empty.getId());
        waitFor("flash-success");
        assertTrue(driver.findElements(By.id("event-row-" + empty.getId())).isEmpty());
        assertTrue(textOf("events-table").contains("Hamlet"));

        click("user-menu-toggle");
        click("menu-admin");
        click("tile-sales");
        assertEquals("1 / 50", textOf("sold-" + sold.getId()));
        assertEquals("1", textOf("total-sold"));
    }
}
