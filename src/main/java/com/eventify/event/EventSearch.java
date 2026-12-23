package com.eventify.event;

public record EventSearch(String q, String city, String category, String when, boolean free) {

    public static EventSearch all() {
        return new EventSearch(null, null, null, null, false);
    }
}
