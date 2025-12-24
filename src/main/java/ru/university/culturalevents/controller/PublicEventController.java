package ru.university.culturalevents.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import ru.university.culturalevents.dto.EventDetails;
import ru.university.culturalevents.dto.EventListItem;
import ru.university.culturalevents.service.EventService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicEventController {

    private final EventService eventService;

    @GetMapping("/events")
    public Page<EventListItem> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long venueId,
            @RequestParam(required = false) BigDecimal priceMin,
            @RequestParam(required = false) BigDecimal priceMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return eventService.publicSearch(q, cityId, categoryId, venueId, priceMin, priceMax, page, size);
    }

    @GetMapping("/events/{id}")
    public EventDetails details(@PathVariable Long id) {
        return eventService.publicGetDetails(id);
    }
}
