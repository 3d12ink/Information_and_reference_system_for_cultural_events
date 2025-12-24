package ru.university.culturalevents.web;

import jakarta.validation.Valid;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.university.culturalevents.dto.EventCreateRequest;
import ru.university.culturalevents.dto.EventListItem;
import ru.university.culturalevents.dto.EventSessionCreateRequest;
import ru.university.culturalevents.model.Event;
import ru.university.culturalevents.model.EventSession;
import ru.university.culturalevents.repo.EventRepository;
import ru.university.culturalevents.repo.EventSessionRepository;
import ru.university.culturalevents.security.AppUserDetails;
import ru.university.culturalevents.service.CatalogService;
import ru.university.culturalevents.service.EventService;

import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.util.List;

@Controller
@RequestMapping("/organizer")
@RequiredArgsConstructor
public class WebOrganizerController {

    private final EventService eventService;
    private final CatalogService catalogService;
    private final EventRepository eventRepository;
    private final EventSessionRepository sessionRepository;

    @GetMapping("/events")
    public String myEvents(
            @AuthenticationPrincipal AppUserDetails user,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model
    ) {
        Page<EventListItem> events = eventService.organizerMyEvents(user.getId(), page, size);
        model.addAttribute("events", events);
        model.addAttribute("size", size);
        return "organizer/events";
    }

    @GetMapping("/events/new")
    public String newEventForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new EventCreateRequest());
        }
        model.addAttribute("categories", catalogService.listCategories());
        model.addAttribute("venues", catalogService.listVenues(null));
        return "organizer/new";
    }

    @PostMapping("/events")
    public String createEvent(
            @AuthenticationPrincipal AppUserDetails user,
            @Valid @ModelAttribute("form") EventCreateRequest form,
            BindingResult bindingResult,
            RedirectAttributes ra
    ) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", bindingResult);
            ra.addFlashAttribute("form", form);
            return "redirect:/organizer/events/new";
        }

        Long id = eventService.organizerCreateEvent(user.getId(), form);
        ra.addFlashAttribute("message", "Мероприятие создано (черновик)");
        return "redirect:/organizer/events/" + id;
    }

    @GetMapping("/events/{eventId}")
    @Transactional(readOnly = true)
    public String editEvent(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long eventId,
            Model model
    ) {
        OrganizerEventEditView view = loadOrganizerEvent(user.getId(), eventId);
        model.addAttribute("view", view);
        model.addAttribute("categories", catalogService.listCategories());
        model.addAttribute("venues", catalogService.listVenues(null));
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", view.toForm());
        }
        if (!model.containsAttribute("sessionForm")) {
            model.addAttribute("sessionForm", new OrganizerSessionForm());
        }
        return "organizer/edit";
    }

    @PostMapping("/events/{eventId}")
    public String updateEvent(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long eventId,
            @Valid @ModelAttribute("form") EventCreateRequest form,
            BindingResult bindingResult,
            RedirectAttributes ra
    ) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", bindingResult);
            ra.addFlashAttribute("form", form);
            return "redirect:/organizer/events/" + eventId;
        }

        eventService.organizerUpdateEvent(user.getId(), eventId, form);
        ra.addFlashAttribute("message", "Изменения сохранены");
        return "redirect:/organizer/events/" + eventId;
    }

    @PostMapping("/events/{eventId}/sessions")
    public String addSession(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long eventId,
            @ModelAttribute("sessionForm") OrganizerSessionForm sessionForm,
            RedirectAttributes ra
    ) {
        EventSessionCreateRequest req = new EventSessionCreateRequest();

        if (sessionForm.getStartTime() == null) {
            ra.addFlashAttribute("message", "Укажите дату и время начала сеанса");
            return "redirect:/organizer/events/" + eventId;
        }

        req.setStartTime(sessionForm.getStartTime().atOffset(ZoneOffset.UTC).toInstant());
        if (sessionForm.getEndTime() != null) {
            req.setEndTime(sessionForm.getEndTime().atOffset(ZoneOffset.UTC).toInstant());
        }
        req.setPrice(sessionForm.getPrice());
        req.setSeatsTotal(sessionForm.getSeatsTotal());
        req.setSeatsAvailable(sessionForm.getSeatsAvailable());

        eventService.organizerAddSession(user.getId(), eventId, req);
        ra.addFlashAttribute("message", "Сеанс добавлен");
        return "redirect:/organizer/events/" + eventId;
    }

    @PostMapping("/events/{eventId}/submit")
    public String submitToModeration(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long eventId,
            RedirectAttributes ra
    ) {
        eventService.organizerSubmitToModeration(user.getId(), eventId);
        ra.addFlashAttribute("message", "Отправлено на модерацию");
        return "redirect:/organizer/events/" + eventId;
    }

    @PostMapping("/events/{eventId}/withdraw")
    public String withdrawFromModeration(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long eventId,
            RedirectAttributes ra
    ) {
        eventService.organizerWithdrawFromModeration(user.getId(), eventId);
        ra.addFlashAttribute("message", "Снято с модерации");
        return "redirect:/organizer/events/" + eventId;
    }

    private OrganizerEventEditView loadOrganizerEvent(Long organizerId, Long eventId) {
        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));

        if (!e.getOrganizer().getId().equals(organizerId)) {
            throw new SecurityException("Нет прав на доступ к мероприятию");
        }

        List<EventSession> sessions = sessionRepository.findByEventIdOrderByStartTimeAsc(eventId);

        List<OrganizerEventEditView.SessionView> s = sessions.stream()
                .map(x -> OrganizerEventEditView.SessionView.builder()
                        .id(x.getId())
                        .startTime(x.getStartTime())
                        .endTime(x.getEndTime())
                        .price(x.getPrice())
                        .seatsTotal(x.getSeatsTotal())
                        .seatsAvailable(x.getSeatsAvailable())
                        .build())
                .toList();

        return OrganizerEventEditView.builder()
                .id(e.getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .categoryId(e.getCategory().getId())
                .venueId(e.getVenue().getId())
                .ageLimit(e.getAgeLimit())
                .priceMin(e.getPriceMin())
                .priceMax(e.getPriceMax())
                .status(e.getStatus().name())
                .sessions(s)
                .build();
    }

    @Builder
    public static class OrganizerEventEditView {
        private Long id;
        private String title;
        private String description;
        private Long categoryId;
        private Long venueId;
        private Integer ageLimit;
        private java.math.BigDecimal priceMin;
        private java.math.BigDecimal priceMax;
        private String status;
        private List<SessionView> sessions;

        public Long getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public Long getCategoryId() { return categoryId; }
        public Long getVenueId() { return venueId; }
        public Integer getAgeLimit() { return ageLimit; }
        public java.math.BigDecimal getPriceMin() { return priceMin; }
        public java.math.BigDecimal getPriceMax() { return priceMax; }
        public String getStatus() { return status; }
        public List<SessionView> getSessions() { return sessions; }

        public EventCreateRequest toForm() {
            EventCreateRequest f = new EventCreateRequest();
            f.setTitle(title);
            f.setDescription(description);
            f.setCategoryId(categoryId);
            f.setVenueId(venueId);
            f.setAgeLimit(ageLimit);
            f.setPriceMin(priceMin);
            f.setPriceMax(priceMax);
            return f;
        }

        @Builder
        public static class SessionView {
            private Long id;
            private java.time.Instant startTime;
            private java.time.Instant endTime;
            private java.math.BigDecimal price;
            private Integer seatsTotal;
            private Integer seatsAvailable;

            public Long getId() { return id; }
            public java.time.Instant getStartTime() { return startTime; }
            public java.time.Instant getEndTime() { return endTime; }
            public java.math.BigDecimal getPrice() { return price; }
            public Integer getSeatsTotal() { return seatsTotal; }
            public Integer getSeatsAvailable() { return seatsAvailable; }
        }
    }
}
