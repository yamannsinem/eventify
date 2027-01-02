package com.eventify.event;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventApiController {

    private final EventService eventService;

    public EventApiController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventResponse> list(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) String city,
                                    @RequestParam(required = false) String category,
                                    @RequestParam(required = false) String when,
                                    @RequestParam(defaultValue = "false") boolean free) {
        return eventService.searchAll(new EventSearch(q, city, category, when, free)).stream()
                .map(EventResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public EventResponse detail(@PathVariable Long id) {
        return EventResponse.from(eventService.findById(id));
    }
}
