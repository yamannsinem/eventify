package com.eventify.event;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class EventForm {

    @NotBlank(message = "Etkinlik adı boş bırakılamaz")
    @Size(max = 120, message = "Etkinlik adı en fazla 120 karakter olabilir")
    private String title;

    @Size(max = 1000, message = "Açıklama en fazla 1000 karakter olabilir")
    private String description;

    @NotNull(message = "Kategori seçin")
    private Long categoryId;

    @NotNull(message = "Sanatçı seçin")
    private Long artistId;

    @NotNull(message = "Mekan seçin")
    private Long venueId;

    @NotNull(message = "Tarih ve saat seçin")
    @Future(message = "Etkinlik tarihi ileri bir tarih olmalıdır")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startsAt;

    @NotNull(message = "Fiyat girin")
    @Min(value = 0, message = "Fiyat negatif olamaz")
    @Max(value = 100000, message = "Fiyat en fazla 100000 TL olabilir")
    private Integer price;

    @Min(value = 0, message = "Fiyat negatif olamaz")
    @Max(value = 100000, message = "Fiyat en fazla 100000 TL olabilir")
    private Integer frontPrice;

    @Min(value = 0, message = "Fiyat negatif olamaz")
    @Max(value = 100000, message = "Fiyat en fazla 100000 TL olabilir")
    private Integer middlePrice;

    private String imageName;

    public EventForm() {
    }

    public static EventForm from(Event event) {
        EventForm form = new EventForm();
        form.setTitle(event.getTitle());
        form.setDescription(event.getDescription());
        form.setCategoryId(event.getCategory().getId());
        form.setArtistId(event.getArtist().getId());
        form.setVenueId(event.getVenue().getId());
        form.setStartsAt(event.getStartsAt());
        form.setPrice(event.getPrice());
        form.setFrontPrice(event.getFrontPrice());
        form.setMiddlePrice(event.getMiddlePrice());
        form.setImageName(event.getImageName());
        return form;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getArtistId() {
        return artistId;
    }

    public void setArtistId(Long artistId) {
        this.artistId = artistId;
    }

    public Long getVenueId() {
        return venueId;
    }

    public void setVenueId(Long venueId) {
        this.venueId = venueId;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public Integer getPrice() {
        return price;
    }

    public Integer getFrontPrice() {
        return frontPrice;
    }

    public void setFrontPrice(Integer frontPrice) {
        this.frontPrice = frontPrice;
    }

    public Integer getMiddlePrice() {
        return middlePrice;
    }

    public void setMiddlePrice(Integer middlePrice) {
        this.middlePrice = middlePrice;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }
}
