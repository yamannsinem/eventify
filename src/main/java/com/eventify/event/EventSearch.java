package com.eventify.event;

import java.time.LocalDate;

public record EventSearch(String q, String city, String category, String when, boolean free,
                          LocalDate from, LocalDate to) {

    public EventSearch(String q, String city, String category, String when, boolean free) {
        this(q, city, category, when, free, null, null);
    }

    public static EventSearch all() {
        return new EventSearch(null, null, null, null, false);
    }
}
