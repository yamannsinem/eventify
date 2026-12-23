package com.eventify.event;

import org.springframework.security.access.AccessDeniedException;

public class EventAccessDeniedException extends AccessDeniedException {

    public EventAccessDeniedException() {
        super("Bu etkinliği yalnızca oluşturan organizatör veya admin yönetebilir");
    }
}
