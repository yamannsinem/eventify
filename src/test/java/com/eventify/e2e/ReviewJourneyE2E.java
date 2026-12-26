package com.eventify.e2e;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.Venue;
import com.eventify.review.Review;
import com.eventify.review.ReviewRepository;
import com.eventify.ticket.Ticket;
import com.eventify.user.Role;
import com.eventify.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Değerlendirme uçtan uca testleri (Selenium)")
class ReviewJourneyE2E extends E2ETestBase {

    @Autowired
    private ReviewRepository reviewRepository;

    @Test
    @DisplayName("Müşteri katıldığı etkinliği Biletlerim'den puanlar, admin yorumu siler ve işlem kaydında görür")
    @Tag("F-24")
    @Tag("F-25")
    void customerReviews_adminDeletes_andSeesItInLog() {
        User organizer = createUser("Ayşe Organizatör", "ayse@eventify.local", "Sifre1234", Role.ORGANIZER);
        User customer = createUser("Ali Can Yılmaz", "ali@eventify.local", "Sifre1234", Role.USER);
        createUser("Demo Admin", "admin@eventify.local", "Admin1234", Role.ADMIN);
        Category konser = categoryRepository.save(new Category("Konser", "kategori-konser.jpg"));
        Artist caz = artistRepository.save(new Artist("Gece Yarısı Caz Orkestrası", null));
        Venue liman = venueRepository.save(new Venue("Liman Sahnesi", "İzmir", 5, 10));
        LocalDateTime startsAt = LocalDateTime.now().minusDays(2);
        Event event = eventRepository.save(new Event("Sonbahar Caz Akşamı", null, konser, caz, liman, organizer, startsAt, 400));
        Ticket ticket = new Ticket(event, customer, "C3", startsAt.minusDays(7), startsAt.minusDays(7).plusMinutes(10));
        ticket.markPaid("EVT-YORUM", startsAt.minusDays(7));
        ticket = ticketRepository.save(ticket);

        login("ali@eventify.local", "Sifre1234");
        click("user-menu-toggle");
        click("menu-tickets");
        click("review-" + ticket.getId());
        click("rating-label-4");
        type("review-comment", "Salon küçüktü ama çok keyifliydi.");
        click("review-submit");

        assertTrue(textOf("review-success").contains("eklendi"));
        assertEquals("4,0", textOf("average-rating"));
        assertTrue(textOf("review-list").contains("Ali Y."));
        logout();

        login("admin@eventify.local", "Admin1234");
        waitFor("user-menu-toggle");
        open("/events/" + event.getId());
        Review review = reviewRepository.findAll().get(0);
        click("delete-review-" + review.getId());
        assertEquals("Yorum silindi.", textOf("review-success"));
        waitFor("no-reviews");

        click("user-menu-toggle");
        click("menu-logs");
        assertTrue(textOf("logs-table").contains("Yorum silindi"));
        assertTrue(textOf("logs-table").contains("ali@eventify.local"));
    }
}
