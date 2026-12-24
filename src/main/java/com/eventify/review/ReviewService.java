package com.eventify.review;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.NotFoundException;
import com.eventify.ticket.TicketRepository;
import com.eventify.ticket.TicketStatus;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final Clock clock;

    public ReviewService(ReviewRepository reviewRepository, EventRepository eventRepository,
                         TicketRepository ticketRepository, UserRepository userRepository,
                         AuditService auditService, Clock clock) {
        this.reviewRepository = reviewRepository;
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Review> forEvent(Long eventId) {
        return reviewRepository.findByEventIdOrderByCreatedAtDescIdDesc(eventId);
    }

    @Transactional(readOnly = true)
    public boolean canReview(Event event, String email) {
        return email != null
                && event.getStartsAt().isBefore(now())
                && ticketRepository.existsByEventIdAndOwnerEmailIgnoreCaseAndStatus(event.getId(), email, TicketStatus.PAID)
                && !reviewRepository.existsByAuthorEmailIgnoreCaseAndEventId(email, event.getId());
    }

    @Transactional
    public Review add(Long eventId, String email, ReviewForm form) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Etkinlik bulunamadı"));
        if (!event.getStartsAt().isBefore(now())) {
            throw new ReviewException("Etkinlik başlamadan değerlendirme yapılamaz.");
        }
        if (!ticketRepository.existsByEventIdAndOwnerEmailIgnoreCaseAndStatus(eventId, email, TicketStatus.PAID)) {
            throw new ReviewException("Yalnızca bu etkinliğe bileti olan müşteriler değerlendirme yapabilir.");
        }
        if (reviewRepository.existsByAuthorEmailIgnoreCaseAndEventId(email, eventId)) {
            throw new ReviewException("Bu etkinliği zaten değerlendirdin.");
        }
        User author = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Kullanıcı bulunamadı"));
        String comment = form.getComment() == null || form.getComment().isBlank() ? null : form.getComment().trim();
        return reviewRepository.save(new Review(author, event, form.getRating(), comment, now()));
    }

    @Transactional
    public Long delete(Long reviewId, String email, boolean admin) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("Yorum bulunamadı"));
        boolean own = review.getAuthor().getEmail().equalsIgnoreCase(email);
        if (!own && !admin) {
            throw new AccessDeniedException("Bu yorum sana ait değil");
        }
        reviewRepository.delete(review);
        if (!own) {
            auditService.record(email, AuditAction.REVIEW_DELETED, review.getEvent().getTitle() + " · "
                    + review.getAuthor().getEmail() + " · " + review.getRating() + " puan");
        }
        return review.getEvent().getId();
    }

    public double average(List<Review> reviews) {
        if (reviews.isEmpty()) {
            return 0;
        }
        double sum = reviews.stream().mapToInt(Review::getRating).sum();
        return Math.round(sum / reviews.size() * 10) / 10.0;
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
