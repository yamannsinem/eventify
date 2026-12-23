package com.eventify.follow;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.NotFoundException;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FollowService {

    private final ArtistFollowRepository artistFollowRepository;
    private final CategoryFollowRepository categoryFollowRepository;
    private final FavoriteRepository favoriteRepository;
    private final ArtistRepository artistRepository;
    private final CategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public FollowService(ArtistFollowRepository artistFollowRepository, CategoryFollowRepository categoryFollowRepository,
                         FavoriteRepository favoriteRepository, ArtistRepository artistRepository,
                         CategoryRepository categoryRepository, EventRepository eventRepository,
                         UserRepository userRepository, Clock clock) {
        this.artistFollowRepository = artistFollowRepository;
        this.categoryFollowRepository = categoryFollowRepository;
        this.favoriteRepository = favoriteRepository;
        this.artistRepository = artistRepository;
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional
    public Artist followArtist(String email, Long artistId) {
        Artist artist = artistRepository.findById(artistId)
                .orElseThrow(() -> new NotFoundException("Sanatçı bulunamadı"));
        if (artistFollowRepository.findByFollowerEmailIgnoreCaseAndArtistId(email, artistId).isEmpty()) {
            artistFollowRepository.save(new ArtistFollow(user(email), artist, now()));
        }
        return artist;
    }

    @Transactional
    public void unfollowArtist(String email, Long artistId) {
        artistFollowRepository.findByFollowerEmailIgnoreCaseAndArtistId(email, artistId)
                .ifPresent(artistFollowRepository::delete);
    }

    @Transactional
    public Category followCategory(String email, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Kategori bulunamadı"));
        if (categoryFollowRepository.findByFollowerEmailIgnoreCaseAndCategoryId(email, categoryId).isEmpty()) {
            categoryFollowRepository.save(new CategoryFollow(user(email), category, now()));
        }
        return category;
    }

    @Transactional
    public void unfollowCategory(String email, Long categoryId) {
        categoryFollowRepository.findByFollowerEmailIgnoreCaseAndCategoryId(email, categoryId)
                .ifPresent(categoryFollowRepository::delete);
    }

    @Transactional
    public boolean toggleFavorite(String email, Long eventId) {
        Optional<Favorite> existing = favoriteRepository.findByOwnerEmailIgnoreCaseAndEventId(email, eventId);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return false;
        }
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Etkinlik bulunamadı"));
        favoriteRepository.save(new Favorite(user(email), event, now()));
        return true;
    }

    @Transactional(readOnly = true)
    public boolean followsArtist(String email, Long artistId) {
        return artistFollowRepository.findByFollowerEmailIgnoreCaseAndArtistId(email, artistId).isPresent();
    }

    @Transactional(readOnly = true)
    public boolean followsCategory(String email, Long categoryId) {
        return categoryFollowRepository.findByFollowerEmailIgnoreCaseAndCategoryId(email, categoryId).isPresent();
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(String email, Long eventId) {
        return favoriteRepository.findByOwnerEmailIgnoreCaseAndEventId(email, eventId).isPresent();
    }

    @Transactional(readOnly = true)
    public long followerCount(Long artistId) {
        return artistFollowRepository.countByArtistId(artistId);
    }

    @Transactional(readOnly = true)
    public List<Artist> followedArtists(String email) {
        return artistFollowRepository.findByFollowerEmailIgnoreCaseOrderByCreatedAtDesc(email).stream()
                .map(ArtistFollow::getArtist)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Category> followedCategories(String email) {
        return categoryFollowRepository.findByFollowerEmailIgnoreCaseOrderByCreatedAtDesc(email).stream()
                .map(CategoryFollow::getCategory)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Event> favorites(String email) {
        return favoriteRepository.findByOwnerEmailIgnoreCaseOrderByEventStartsAtAsc(email).stream()
                .map(Favorite::getEvent)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Event> feed(String email) {
        Set<Long> artistIds = followedArtists(email).stream().map(Artist::getId).collect(Collectors.toSet());
        Set<Long> categoryIds = followedCategories(email).stream().map(Category::getId).collect(Collectors.toSet());
        if (artistIds.isEmpty() && categoryIds.isEmpty()) {
            return List.of();
        }
        return eventRepository.findByStartsAtAfterOrderByStartsAtAsc(now()).stream()
                .filter(event -> artistIds.contains(event.getArtist().getId())
                        || categoryIds.contains(event.getCategory().getId()))
                .toList();
    }

    private User user(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Kullanıcı bulunamadı"));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
