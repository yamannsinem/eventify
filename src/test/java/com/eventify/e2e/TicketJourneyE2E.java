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

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Bilet satın alma uçtan uca testleri (Selenium)")
class TicketJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Ziyaretçi giriş yapar, iki koltuk seçer, öder ve biletlerini görür")
    @Tag("F-11")
    @Tag("F-13")
    void customer_buysTwoSeats() {
        Event event = createEvent(LocalDateTime.now().plusDays(5));
        createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);

        open("/events/" + event.getId());
        click("login-to-buy");
        type("email", "can@eventify.local");
        type("password", "Sifre1234");
        click("login-button");

        click("seat-A1");
        click("seat-A2");
        assertEquals("A1, A2", textOf("selected-seats"));
        click("hold-button");

        assertEquals("₺600", textOf("checkout-total"));
        click("pay-button");

        assertTrue(textOf("flash-success").contains("2 biletin"));
        assertEquals("2", textOf("ticket-count"));
    }

    @Test
    @DisplayName("Müşteri biletini iptal eder, bilet İptal edildi olarak görünür")
    @Tag("F-14")
    void customer_cancelsTicket() {
        Event event = createEvent(LocalDateTime.now().plusDays(5));
        User customer = createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);
        LocalDateTime now = LocalDateTime.now();
        Ticket ticket = new Ticket(event, customer, "B2", now, now.plusMinutes(10));
        ticket.markPaid("EVT-SELENIUM", now);
        ticket = ticketRepository.save(ticket);

        login("can@eventify.local", "Sifre1234");
        click("user-menu-toggle");
        click("menu-tickets");
        click("cancel-" + ticket.getId());

        assertTrue(textOf("flash-success").contains("EVT-SELENIUM"));
        assertEquals("İptal edildi", textOf("status-" + ticket.getId()));
    }

    private Event createEvent(LocalDateTime startsAt) {
        User organizer = createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 5, 10));
        return eventRepository.save(new Event("Hamlet", null, tiyatro, kent, gar, organizer, startsAt, 300));
    }
}
