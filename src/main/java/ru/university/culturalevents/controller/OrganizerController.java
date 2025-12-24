package ru.university.culturalevents.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.culturalevents.dto.EventCreateRequest;
import ru.university.culturalevents.dto.EventListItem;
import ru.university.culturalevents.dto.EventSessionCreateRequest;
import ru.university.culturalevents.service.EventService;

@RestController
@RequestMapping("/api/organizer")
@RequiredArgsConstructor
public class OrganizerController {

    private final EventService eventService;

    @PostMapping("/events")
    public ResponseEntity<?> createEvent(@Valid @RequestBody EventCreateRequest req) {
        Long organizerId = CurrentUser.principal().getId();
        Long id = eventService.organizerCreateEvent(organizerId, req);
        return ResponseEntity.ok(id);
    }

    @PutMapping("/events/{eventId}")
    public ResponseEntity<?> updateEvent(@PathVariable Long eventId, @Valid @RequestBody EventCreateRequest req) {
        Long organizerId = CurrentUser.principal().getId();
        eventService.organizerUpdateEvent(organizerId, eventId, req);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/events/{eventId}/sessions")
    public ResponseEntity<?> addSession(@PathVariable Long eventId, @Valid @RequestBody EventSessionCreateRequest req) {
        Long organizerId = CurrentUser.principal().getId();
        Long id = eventService.organizerAddSession(organizerId, eventId, req);
        return ResponseEntity.ok(id);
    }

    @PostMapping("/events/{eventId}/submit")
    public ResponseEntity<?> submit(@PathVariable Long eventId) {
        Long organizerId = CurrentUser.principal().getId();
        eventService.organizerSubmitToModeration(organizerId, eventId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/events/{eventId}/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable Long eventId) {
        Long organizerId = CurrentUser.principal().getId();
        eventService.organizerWithdrawFromModeration(organizerId, eventId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/events")
    public Page<EventListItem> myEvents(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {
        Long organizerId = CurrentUser.principal().getId();
        return eventService.organizerMyEvents(organizerId, page, size);
    }
}
