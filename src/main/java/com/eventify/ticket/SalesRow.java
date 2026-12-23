package com.eventify.ticket;

import com.eventify.event.Event;

public record SalesRow(Event event, int sold, int capacity, int revenue) {

    public int occupancy() {
        return capacity == 0 ? 0 : sold * 100 / capacity;
    }
}
