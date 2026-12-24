package com.eventify.event;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import com.eventify.ticket.TicketRepository;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;

@Service
public class EventService {

    private static final Locale TURKISH = Locale.forLanguageTag("tr");

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final ArtistRepository artistRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final AuditService auditService;
    private final Clock clock;

    public EventService(EventRepository eventRepository, CategoryRepository categoryRepository,
                        ArtistRepository artistRepository, VenueRepository venueRepository,
                        UserRepository userRepository, TicketRepository ticketRepository,
                        AuditService auditService, Clock clock) {
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.auditService = auditService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Event> search(EventSearch search) {
        LocalDateTime now = LocalDateTime.now(clock);
        return eventRepository.findByStartsAtAfterOrderByStartsAtAsc(now).stream()
                .filter(event -> matchesText(event, search.q()))
                .filter(event -> isBlank(search.city()) || event.getVenue().getCity().equalsIgnoreCase(search.city()))
                .filter(event -> isBlank(search.category()) || event.getCategory().getName().equalsIgnoreCase(search.category()))
                .filter(event -> !search.free() || event.isFree())
                .filter(event -> matchesDate(event, search.when(), now.toLocalDate()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Event> upcoming(int limit) {
        return search(EventSearch.all()).stream().limit(limit).toList();
    }

    @Transactional(readOnly = true)
    public List<Event> upcomingByArtist(Long artistId) {
        return eventRepository.findByArtistIdAndStartsAtAfterOrderByStartsAtAsc(artistId, LocalDateTime.now(clock));
    }

    @Transactional(readOnly = true)
    public Event findById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Etkinlik bulunamadı"));
    }

    @Transactional(readOnly = true)
    public List<Event> findForManager(String email, boolean admin) {
        if (admin) {
            return eventRepository.findAllByOrderByStartsAtAsc();
        }
        return eventRepository.findByOrganizerEmailIgnoreCaseOrderByStartsAtAsc(email);
    }

    @Transactional(readOnly = true)
    public Event findManageable(Long id, String email, boolean admin) {
        Event event = findById(id);
        if (!admin && !event.getOrganizer().getEmail().equalsIgnoreCase(email)) {
            throw new EventAccessDeniedException();
        }
        return event;
    }

    @Transactional
    public Event create(EventForm form, String organizerEmail) {
        User organizer = userRepository.findByEmailIgnoreCase(organizerEmail)
                .orElseThrow(() -> new NotFoundException("Kullanıcı bulunamadı"));
        Event event = new Event(
                form.getTitle().trim(),
                cleanDescription(form.getDescription()),
                findCategory(form.getCategoryId()),
                findArtist(form.getArtistId()),
                findVenue(form.getVenueId()),
                organizer,
                form.getStartsAt(),
                form.getPrice());
        event.setImageName(validImage(form.getImageName()));
        return eventRepository.save(event);
    }

    @Transactional
    public Event update(Long id, EventForm form, String email, boolean admin) {
        Event event = findManageable(id, email, admin);
        event.setTitle(form.getTitle().trim());
        event.setDescription(cleanDescription(form.getDescription()));
        event.setCategory(findCategory(form.getCategoryId()));
        event.setArtist(findArtist(form.getArtistId()));
        event.setVenue(findVenue(form.getVenueId()));
        event.setStartsAt(form.getStartsAt());
        event.setPrice(form.getPrice());
        event.setImageName(validImage(form.getImageName()));
        return eventRepository.save(event);
    }

    @Transactional
    public void delete(Long id, String email, boolean admin) {
        Event event = findManageable(id, email, admin);
        if (ticketRepository.existsByEventId(id)) {
            throw new EventHasTicketsException(event.getTitle());
        }
        eventRepository.delete(event);
        if (admin) {
            auditService.record(email, AuditAction.EVENT_DELETED, event.getTitle() + " (" + event.getOrganizer().getEmail() + ")");
        }
    }

    private boolean matchesText(Event event, String q) {
        if (isBlank(q)) {
            return true;
        }
        String text = q.trim().toLowerCase(TURKISH);
        return event.getTitle().toLowerCase(TURKISH).contains(text)
                || event.getArtist().getName().toLowerCase(TURKISH).contains(text)
                || event.getVenue().getName().toLowerCase(TURKISH).contains(text)
                || event.getVenue().getCity().toLowerCase(TURKISH).contains(text)
                || event.getCategory().getName().toLowerCase(TURKISH).contains(text);
    }

    private boolean matchesDate(Event event, String when, LocalDate today) {
        LocalDate day = event.getStartsAt().toLocalDate();
        if ("today".equals(when)) {
            return day.equals(today);
        }
        if ("tomorrow".equals(when)) {
            return day.equals(today.plusDays(1));
        }
        if ("weekend".equals(when)) {
            LocalDate saturday = today.getDayOfWeek() == DayOfWeek.SUNDAY
                    ? today.minusDays(1)
                    : today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));
            return day.equals(saturday) || day.equals(saturday.plusDays(1));
        }
        return true;
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Kategori bulunamadı"));
    }

    private Artist findArtist(Long id) {
        return artistRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sanatçı bulunamadı"));
    }

    private Venue findVenue(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Mekan bulunamadı"));
    }

    private static String validImage(String imageName) {
        return imageName != null && CatalogService.IMAGES.contains(imageName) ? imageName : null;
    }

    private static String cleanDescription(String description) {
        return description == null || description.isBlank() ? null : description.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
