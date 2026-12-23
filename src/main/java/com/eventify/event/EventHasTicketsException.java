package com.eventify.event;

public class EventHasTicketsException extends RuntimeException {

    public EventHasTicketsException(String title) {
        super(title + " için bilet satıldığı için etkinlik silinemez.");
    }
}
