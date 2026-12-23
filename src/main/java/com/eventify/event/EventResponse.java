package com.eventify.event;

import java.time.LocalDateTime;

public record EventResponse(Long id, String title, String category, String artist, String venue,
                            String city, LocalDateTime startsAt, int price, int capacity) {

    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getCategory().getName(),
                event.getArtist().getName(),
                event.getVenue().getName(),
                event.getVenue().getCity(),
                event.getStartsAt(),
                event.getPrice(),
                event.getVenue().getCapacity());
    }
}
