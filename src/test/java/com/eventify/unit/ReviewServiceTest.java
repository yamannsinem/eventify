package com.eventify.unit;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import com.eventify.event.Artist;
import com.eventify.event.Category;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.review.Review;
import com.eventify.review.ReviewException;
import com.eventify.review.ReviewForm;
import com.eventify.review.ReviewRepository;
import com.eventify.review.ReviewService;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketStatus;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ReviewService birim testleri")
class ReviewServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 22, 12, 0);
    private static final String EMAIL = "musteri@eventify.local";
    private static final String ADMIN = "admin@eventify.local";

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    private ReviewService reviewService;

    private final User organizer = new User("Organizatör", "org@eventify.local", "hash", Role.ORGANIZER);
    private final User customer = new User("Ayşe Nur Kaya", EMAIL, "hash", Role.USER);

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        reviewService = new ReviewService(reviewRepository, eventRepository, ticketRepository, userRepository, auditService, clock);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(customer));
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("Etkinlik başlamadan değerlendirme yapılamaz")
    @Tag("F-24")
    void add_beforeEventStarts_isRejected() {
        givenEvent(NOW.plusHours(2));
        givenPaidTicket(true);

        ReviewException error = assertThrows(ReviewException.class, () -> reviewService.add(1L, EMAIL, form(5, "Süper")));

        assertTrue(error.getMessage().contains("başlamadan"));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("Etkinliğe ödenmiş bileti olmayan müşteri değerlendirme yapamaz")
    @Tag("F-24")
    void add_withoutPaidTicket_isRejected() {
        givenEvent(NOW.minusDays(1));
        givenPaidTicket(false);

        ReviewException error = assertThrows(ReviewException.class, () -> reviewService.add(1L, EMAIL, form(4, null)));

        assertTrue(error.getMessage().contains("bileti olan"));
    }

    @Test
    @DisplayName("Aynı etkinlik ikinci kez değerlendirilemez")
    @Tag("F-24")
    void add_secondTime_isRejected() {
        givenEvent(NOW.minusDays(1));
        givenPaidTicket(true);
        when(reviewRepository.existsByAuthorEmailIgnoreCaseAndEventId(EMAIL, 1L)).thenReturn(true);

        assertThrows(ReviewException.class, () -> reviewService.add(1L, EMAIL, form(3, "Tekrar")));
    }

    @Test
    @DisplayName("Bileti olan müşteri etkinlikten sonra puan ve yorum bırakır, boş yorum kaydedilmez")
    @Tag("F-24")
    void add_afterEventWithTicket_savesReview() {
        Event event = givenEvent(NOW.minusDays(1));
        givenPaidTicket(true);

        Review review = reviewService.add(1L, EMAIL, form(5, "  Harika bir geceydi.  "));
        Review noComment = reviewService.add(1L, EMAIL, form(4, "   "));

        assertEquals(5, review.getRating());
        assertEquals("Harika bir geceydi.", review.getComment());
        assertEquals(event, review.getEvent());
        assertNull(noComment.getComment());
        assertTrue(reviewService.canReview(event, EMAIL));
    }

    @Test
    @DisplayName("Müşteri başkasının yorumunu silemez")
    @Tag("F-24")
    @Tag("G-04")
    void delete_othersReview_isForbidden() {
        givenReview(9L, customer);

        assertThrows(AccessDeniedException.class, () -> reviewService.delete(9L, "baska@eventify.local", false));
        verify(reviewRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Admin her yorumu silebilir ve silme işlem kaydına yazılır")
    @Tag("F-24")
    @Tag("F-25")
    void delete_byAdmin_recordsAudit() {
        Review review = givenReview(9L, customer);

        Long eventId = reviewService.delete(9L, ADMIN, true);

        assertEquals(1L, eventId);
        verify(reviewRepository).delete(review);
        verify(auditService).record(eq(ADMIN), eq(AuditAction.REVIEW_DELETED), contains(EMAIL));
    }

    @Test
    @DisplayName("Müşteri kendi yorumunu silebilir, bu işlem admin kaydına girmez")
    @Tag("F-24")
    void delete_ownReview_withoutAudit() {
        Review review = givenReview(9L, customer);

        reviewService.delete(9L, EMAIL, false);

        verify(reviewRepository).delete(review);
        verify(auditService, never()).record(anyString(), any(), anyString());
    }

    @Test
    @DisplayName("Ortalama puan bir ondalığa yuvarlanır, yorumcunun soyadı kısaltılır")
    @Tag("F-24")
    void average_andAuthorName() {
        Event event = givenEvent(NOW.minusDays(1));
        List<Review> reviews = List.of(review(event, 5), review(event, 4), review(event, 4));

        assertEquals(4.3, reviewService.average(reviews));
        assertEquals(0, reviewService.average(List.of()));
        assertEquals("Ayşe K.", reviews.get(0).getAuthorName());
        assertFalse(reviewService.canReview(event, null));
    }

    private Event givenEvent(LocalDateTime startsAt) {
        Event event = new Event("Hamlet", null, new Category("Tiyatro", "kategori-tiyatro.jpg"), new Artist("Kent Tiyatrosu", null),
                new Venue("Gar Sahnesi", "Ankara", 5, 10), organizer, startsAt, 300);
        ReflectionTestUtils.setField(event, "id", 1L);
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        return event;
    }

    private void givenPaidTicket(boolean exists) {
        when(ticketRepository.existsByEventIdAndOwnerEmailIgnoreCaseAndStatus(1L, EMAIL, TicketStatus.PAID)).thenReturn(exists);
    }

    private Review givenReview(Long id, User author) {
        Review review = review(givenEvent(NOW.minusDays(1)), 2);
        ReflectionTestUtils.setField(review, "id", id);
        when(reviewRepository.findById(id)).thenReturn(Optional.of(review));
        return review;
    }

    private Review review(Event event, int rating) {
        return new Review(customer, event, rating, null, NOW);
    }

    private static ReviewForm form(int rating, String comment) {
        ReviewForm form = new ReviewForm();
        form.setRating(rating);
        form.setComment(comment);
        return form;
    }
}
