package com.eventify.event;

import com.eventify.ticket.TicketRepository;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.text.Collator;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EventService {

    private static final Locale TURKISH = Locale.forLanguageTag("tr");

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final ArtistRepository artistRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final Clock clock;

    public EventService(EventRepository eventRepository, CategoryRepository categoryRepository,
                        ArtistRepository artistRepository, VenueRepository venueRepository,
                        UserRepository userRepository, TicketRepository ticketRepository, Clock clock) {
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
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
                .filter(event -> inRange(event, search.from(), search.to()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CityCount> cityCounts() {
        Map<String, Long> counts = search(EventSearch.all()).stream()
                .collect(Collectors.groupingBy(event -> event.getVenue().getCity(), Collectors.counting()));
        Collator collator = Collator.getInstance(TURKISH);
        return counts.entrySet().stream()
                .map(entry -> new CityCount(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(CityCount::count).reversed()
                        .thenComparing(CityCount::name, collator))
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
        event.setZonePrices(form.getFrontPrice(), form.getMiddlePrice());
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
        event.setZonePrices(form.getFrontPrice(), form.getMiddlePrice());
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
    }

    private boolean matchesText(Event event, String q) {
        if (isBlank(q)) {
            return true;
        }
        String text = searchable(q.trim());
        return searchable(event.getTitle()).contains(text)
                || searchable(event.getArtist().getName()).contains(text)
                || searchable(event.getVenue().getName()).contains(text)
                || searchable(event.getVenue().getCity()).contains(text)
                || searchable(event.getCategory().getName()).contains(text);
    }

    private static String searchable(String value) {
        StringBuilder result = new StringBuilder();
        for (char c : value.toLowerCase(TURKISH).toCharArray()) {
            result.append(switch (c) {
                case 'ç' -> 'c';
                case 'ğ' -> 'g';
                case 'ı', 'î' -> 'i';
                case 'ö' -> 'o';
                case 'ş' -> 's';
                case 'ü', 'û' -> 'u';
                case 'â' -> 'a';
                default -> c;
            });
        }
        return result.toString();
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
        if ("week".equals(when)) {
            return !day.isAfter(today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)));
        }
        if ("month".equals(when)) {
            return day.getMonth() == today.getMonth() && day.getYear() == today.getYear();
        }
        if ("nextmonth".equals(when)) {
            LocalDate next = today.plusMonths(1);
            return day.getMonth() == next.getMonth() && day.getYear() == next.getYear();
        }
        return true;
    }

    private boolean inRange(Event event, LocalDate from, LocalDate to) {
        LocalDate start = from;
        LocalDate end = to;
        if (start != null && end != null && start.isAfter(end)) {
            start = to;
            end = from;
        }
        LocalDate day = event.getStartsAt().toLocalDate();
        return (start == null || !day.isBefore(start)) && (end == null || !day.isAfter(end));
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
