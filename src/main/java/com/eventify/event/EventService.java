package com.eventify.event;

import com.eventify.ticket.TicketRepository;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EventService {

    public static final int PAGE_SIZE = 12;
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
    public Page<Event> search(EventSearch search, int page) {
        PageRequest request = PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("startsAt").ascending());
        return eventRepository.findAll(EventSpecifications.matching(search, LocalDateTime.now(clock)), request);
    }

    @Transactional(readOnly = true)
    public List<Event> searchAll(EventSearch search) {
        return eventRepository.findAll(EventSpecifications.matching(search, LocalDateTime.now(clock)),
                Sort.by("startsAt").ascending());
    }

    @Transactional(readOnly = true)
    public List<CityCount> cityCounts() {
        Map<String, Long> counts = eventRepository.findByStartsAtAfterOrderByStartsAtAsc(LocalDateTime.now(clock)).stream()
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
        return eventRepository.findAll(EventSpecifications.matching(EventSearch.all(), LocalDateTime.now(clock)),
                PageRequest.of(0, limit, Sort.by("startsAt").ascending())).getContent();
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
}
