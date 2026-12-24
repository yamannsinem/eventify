package com.eventify.event;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CatalogService {

    public static final List<String> IMAGES = List.of(
            "kategori-konser.jpg",
            "kategori-tiyatro.jpg",
            "kategori-standup.jpg",
            "kategori-festival.jpg",
            "hero-konser.jpg",
            "giris-sahne.jpg",
            "panel-isiklar.jpg",
            "akustik-gitar.jpg",
            "bale.jpg",
            "caz-saksafon.jpg",
            "caz-trompet.jpg",
            "dans.jpg",
            "dj-gecesi.jpg",
            "elektronik-kulup.jpg",
            "festival-gunbatimi.jpg",
            "klasik-orkestra.jpg",
            "konser-konfeti.jpg",
            "konser-sahne.jpg",
            "opera.jpg",
            "rock-konser.jpg",
            "spor-arena.jpg",
            "spor-basketbol.jpg",
            "spor-bisiklet.jpg",
            "spor-boks.jpg",
            "spor-futbol.jpg",
            "spor-kosu.jpg",
            "standup-neon.jpg",
            "standup-sahne.jpg",
            "tiyatro-salon.jpg");

    private final CategoryRepository categoryRepository;
    private final ArtistRepository artistRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final AuditService auditService;

    public CatalogService(CategoryRepository categoryRepository, ArtistRepository artistRepository,
                          VenueRepository venueRepository, EventRepository eventRepository,
                          AuditService auditService) {
        this.categoryRepository = categoryRepository;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<Category> findCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public Category createCategory(CategoryForm form, String adminEmail) {
        String name = form.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("Bu isimde bir kategori zaten var");
        }
        String image = form.getImageName() != null && IMAGES.contains(form.getImageName()) ? form.getImageName() : "panel-isiklar.jpg";
        Category category = categoryRepository.save(new Category(name, image));
        auditService.record(adminEmail, AuditAction.CATEGORY_CREATED, name);
        return category;
    }

    @Transactional
    public void deleteCategory(Long id, String adminEmail) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Kategori bulunamadı"));
        if (eventRepository.existsByCategoryId(id)) {
            throw new CategoryInUseException(category.getName());
        }
        categoryRepository.delete(category);
        auditService.record(adminEmail, AuditAction.CATEGORY_DELETED, category.getName());
    }

    @Transactional(readOnly = true)
    public Optional<Category> findCategoryByName(String name) {
        return name == null || name.isBlank() ? Optional.empty() : categoryRepository.findFirstByNameIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Artist> findArtists() {
        return artistRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Artist findArtist(Long id) {
        return artistRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sanatçı bulunamadı"));
    }

    @Transactional
    public Artist createArtist(ArtistForm form) {
        String name = form.getName().trim();
        if (artistRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("Bu isimde bir sanatçı zaten var");
        }
        String bio = form.getBio() == null || form.getBio().isBlank() ? null : form.getBio().trim();
        return artistRepository.save(new Artist(name, bio));
    }

    @Transactional(readOnly = true)
    public List<Venue> findVenues() {
        return venueRepository.findAllByOrderByCityAscNameAsc();
    }

    @Transactional(readOnly = true)
    public List<String> findCities() {
        return venueRepository.findCities();
    }

    @Transactional
    public Venue createVenue(VenueForm form) {
        return venueRepository.save(new Venue(
                form.getName().trim(), form.getCity().trim(), form.getRowCount(), form.getSeatsPerRow()));
    }
}
