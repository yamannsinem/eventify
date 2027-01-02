package com.eventify.event;

import com.eventify.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 1000)
    private String description;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(optional = false)
    @JoinColumn(name = "artist_id")
    private Artist artist;

    @ManyToOne(optional = false)
    @JoinColumn(name = "venue_id")
    private Venue venue;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organizer_id")
    private User organizer;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(nullable = false)
    private int price;

    @Column(name = "front_price")
    private Integer frontPrice;

    @Column(name = "middle_price")
    private Integer middlePrice;

    @Column(name = "image_name", length = 60)
    private String imageName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Event() {
    }

    public Event(String title, String description, Category category, Artist artist, Venue venue,
                 User organizer, LocalDateTime startsAt, int price) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.artist = artist;
        this.venue = venue;
        this.organizer = organizer;
        this.startsAt = startsAt;
        this.price = price;
        this.createdAt = LocalDateTime.now();
    }

    public boolean isFree() {
        return getMaxPrice() == 0;
    }

    public void setZonePrices(Integer frontPrice, Integer middlePrice) {
        this.frontPrice = frontPrice;
        this.middlePrice = middlePrice;
    }

    public int zoneOf(String seatOrRow) {
        int row = Character.toUpperCase(seatOrRow.charAt(0)) - 'A';
        return Math.min(2, row * 3 / Math.max(1, venue.getRowCount()));
    }

    public int priceOfZone(int zone) {
        if (zone == 0 && frontPrice != null) {
            return frontPrice;
        }
        if (zone == 1 && middlePrice != null) {
            return middlePrice;
        }
        return price;
    }

    public int priceForSeat(String seatLabel) {
        return priceOfZone(zoneOf(seatLabel));
    }

    public int getMinPrice() {
        return IntStream.rangeClosed(0, 2).map(this::priceOfZone).min().orElse(price);
    }

    public int getMaxPrice() {
        return IntStream.rangeClosed(0, 2).map(this::priceOfZone).max().orElse(price);
    }

    public boolean hasPriceZones() {
        return getMinPrice() != getMaxPrice();
    }

    public List<PriceZone> getPriceZones() {
        List<PriceZone> zones = new ArrayList<>();
        List<String> rows = venue.getRowLabels();
        for (int zone = 0; zone < 3; zone++) {
            int current = zone;
            List<String> inZone = rows.stream().filter(row -> zoneOf(row) == current).toList();
            if (!inZone.isEmpty()) {
                String range = inZone.size() == 1
                        ? inZone.get(0)
                        : inZone.get(0) + "-" + inZone.get(inZone.size() - 1);
                zones.add(new PriceZone(zone + 1, range, priceOfZone(zone)));
            }
        }
        return zones;
    }

    public String getImage() {
        return imageName != null ? imageName : category.getImageName();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public Venue getVenue() {
        return venue;
    }

    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    public User getOrganizer() {
        return organizer;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public int getPrice() {
        return price;
    }

    public Integer getFrontPrice() {
        return frontPrice;
    }

    public Integer getMiddlePrice() {
        return middlePrice;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
