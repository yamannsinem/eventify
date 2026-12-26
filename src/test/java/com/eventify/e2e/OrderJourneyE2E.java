package com.eventify.e2e;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.Venue;
import com.eventify.order.Coupon;
import com.eventify.user.Role;
import com.eventify.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Sipariş ve kupon uçtan uca testleri (Selenium)")
class OrderJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Müşteri yanlış kuponda hata görür, doğru kuponla öder, Siparişlerim'de indirimi ve iadeyi görür")
    @Tag("F-22")
    @Tag("F-23")
    @Tag("F-14")
    void customer_paysWithCoupon_thenSeesOrderAndRefund() {
        Event event = createEvent(LocalDateTime.now().plusDays(5), 400);
        createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);
        couponRepository.save(new Coupon("KIS25", 25, 10, LocalDate.now().plusDays(10), LocalDateTime.now()));

        login("can@eventify.local", "Sifre1234");
        waitFor("user-menu-toggle");
        open("/events/" + event.getId());
        click("seat-A1");
        click("seat-A2");
        click("hold-button");

        type("coupon-code", "YANLIS");
        click("pay-button");
        assertEquals("Kupon kodu geçersiz.", textOf("flash-error"));

        type("coupon-code", "kis25");
        click("pay-button");
        assertTrue(textOf("flash-success").contains("₺200 indirim"));

        click("user-menu-toggle");
        click("menu-orders");
        String orderId = waitFor("orders-table").findElement(By.cssSelector("tbody tr")).getDomAttribute("id").replace("order-", "");
        assertEquals("₺600", textOf("total-" + orderId));
        assertTrue(textOf("discount-" + orderId).contains("KIS25"));
        assertEquals("Ödendi", textOf("payment-" + orderId));

        click("tickets-link");
        waitFor("ticket-count");
        driver.findElements(By.cssSelector("button[id^='cancel-']")).get(0).click();
        assertTrue(textOf("flash-success").contains("₺300 iade"));

        click("orders-link");
        assertEquals("Kısmi iade", textOf("payment-" + orderId));
    }

    private Event createEvent(LocalDateTime startsAt, int price) {
        User organizer = createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 5, 10));
        return eventRepository.save(new Event("Hamlet", null, tiyatro, kent, gar, organizer, startsAt, price));
    }
}
