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

@DisplayName("Organizatör paneli uçtan uca testleri (Selenium)")
class OrganizerJourneyE2E extends E2ETestBase {

    @Test
    @DisplayName("Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür")
    @Tag("F-09")
    @Tag("F-08")
    @Tag("F-15")
    void organizer_managesCatalogEditsEvent_andSeesSales() {
        User organizer = createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        User customer = createUser("Can Müşteri", "can@eventify.local", "Sifre1234", Role.USER);
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 5, 10));
        LocalDateTime now = LocalDateTime.now();
        Event event = eventRepository.save(new Event("Hamlet", null, tiyatro, kent, gar, organizer, now.plusDays(5), 300));
        Ticket ticket = new Ticket(event, customer, "A1", now, now.plusMinutes(10));
        ticket.markPaid("EVT-SATIS", now);
        ticketRepository.save(ticket);

        login("ayse@eventify.local", "Sifre1234");
        click("user-menu-toggle");
        click("menu-organizer");
        click("tile-artists");
        type("name", "Deniz Aksoy");
        type("bio", "Akustik pop şarkıcısı");
        click("save-artist-button");
        waitFor("flash-success");
        assertTrue(textOf("artists-table").contains("Deniz Aksoy"));

        click("user-menu-toggle");
        click("menu-organizer");
        click("tile-venues");
        type("name", "Moda Sahnesi");
        choose("city", "İstanbul");
        type("rowCount", "6");
        type("seatsPerRow", "12");
        click("save-venue-button");
        waitFor("flash-success");
        assertTrue(textOf("venues-table").contains("Moda Sahnesi"));

        click("user-menu-toggle");
        click("menu-my-events");
        click("edit-" + event.getId());
        type("price", "350");
        type("frontPrice", "900");
        click("save-event-button");
        waitFor("flash-success");
        assertTrue(textOf("event-row-" + event.getId()).contains("₺350 - ₺900"));

        click("user-menu-toggle");
        click("menu-sales");
        assertEquals("1 / 50", textOf("sold-" + event.getId()));
        assertEquals("1", textOf("total-sold"));
    }
}
