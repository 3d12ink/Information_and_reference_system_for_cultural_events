package ru.university.culturalevents.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.culturalevents.dto.*;
import ru.university.culturalevents.model.*;
import ru.university.culturalevents.model.enums.EventStatus;
import ru.university.culturalevents.repo.*;
import ru.university.culturalevents.service.spec.EventSpecifications;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final VenueRepository venueRepository;
    private final EventSessionRepository sessionRepository;

    @Transactional(readOnly = true)
    public Page<EventListItem> publicSearch(String q, Long cityId, Long categoryId, Long venueId,
                                           java.math.BigDecimal priceMin, java.math.BigDecimal priceMax,
                                           int page, int size) {

        Specification<Event> spec = Specification.where(EventSpecifications.hasStatus(EventStatus.PUBLISHED));

        if (q != null && !q.isBlank()) spec = spec.and(EventSpecifications.titleOrDescriptionLike(q));
        if (cityId != null) spec = spec.and(EventSpecifications.hasCityId(cityId));
        if (categoryId != null) spec = spec.and(EventSpecifications.hasCategoryId(categoryId));
        if (venueId != null) spec = spec.and(EventSpecifications.hasVenueId(venueId));
        if (priceMin != null) spec = spec.and(EventSpecifications.priceMinGte(priceMin));
        if (priceMax != null) spec = spec.and(EventSpecifications.priceMaxLte(priceMax));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return eventRepository.findAll(spec, pageable).map(this::toListItem);
    }

    @Transactional(readOnly = true)
    public EventDetails publicGetDetails(Long eventId) {
        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));
        if (e.getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalArgumentException("Мероприятие не опубликовано");
        }

        List<EventSession> sessions = sessionRepository.findByEventIdOrderByStartTimeAsc(eventId);
        return toDetails(e, sessions);
    }

    @Transactional
    public Long organizerCreateEvent(Long organizerId, EventCreateRequest req) {
        Category c = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));
        Venue v = venueRepository.findById(req.getVenueId())
                .orElseThrow(() -> new IllegalArgumentException("Площадка не найдена"));

        // organizerId проверяется на уровне контроллера/безопасности; здесь используем reference
        User organizerRef = User.builder().id(organizerId).build();

        Event e = Event.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .category(c)
                .venue(v)
                .organizer(organizerRef)
                .ageLimit(req.getAgeLimit())
                .priceMin(req.getPriceMin())
                .priceMax(req.getPriceMax())
                .status(EventStatus.DRAFT)
                .build();

        return eventRepository.save(e).getId();
    }

    @Transactional
    public void organizerUpdateEvent(Long organizerId, Long eventId, EventCreateRequest req) {
        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));
        if (!e.getOrganizer().getId().equals(organizerId)) {
            throw new SecurityException("Нет прав на редактирование");
        }
        if (e.getStatus() != EventStatus.DRAFT) {
            throw new IllegalArgumentException("Редактирование доступно только для черновика");
        }

        Category c = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));
        Venue v = venueRepository.findById(req.getVenueId())
                .orElseThrow(() -> new IllegalArgumentException("Площадка не найдена"));

        e.setTitle(req.getTitle());
        e.setDescription(req.getDescription());
        e.setCategory(c);
        e.setVenue(v);
        e.setAgeLimit(req.getAgeLimit());
        e.setPriceMin(req.getPriceMin());
        e.setPriceMax(req.getPriceMax());
        eventRepository.save(e);
    }

    @Transactional
    public Long organizerAddSession(Long organizerId, Long eventId, EventSessionCreateRequest req) {
        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));
        if (!e.getOrganizer().getId().equals(organizerId)) {
            throw new SecurityException("Нет прав");
        }
        if (e.getStatus() != EventStatus.DRAFT) {
            throw new IllegalArgumentException("Добавление сеансов доступно только для черновика");
        }

        EventSession s = EventSession.builder()
                .event(e)
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .price(req.getPrice())
                .seatsTotal(req.getSeatsTotal())
                .seatsAvailable(req.getSeatsAvailable())
                .build();

        return sessionRepository.save(s).getId();
    }

    @Transactional
    public void organizerSubmitToModeration(Long organizerId, Long eventId) {
        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));
        if (!e.getOrganizer().getId().equals(organizerId)) {
            throw new SecurityException("Нет прав");
        }
        if (e.getStatus() != EventStatus.DRAFT) {
            throw new IllegalArgumentException("Отправить можно только черновик");
        }
        e.setStatus(EventStatus.ON_MODERATION);
        eventRepository.save(e);
    }

    @Transactional
    public void organizerWithdrawFromModeration(Long organizerId, Long eventId) {
        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));
        if (!e.getOrganizer().getId().equals(organizerId)) {
            throw new SecurityException("Нет прав");
        }
        if (e.getStatus() != EventStatus.ON_MODERATION) {
            throw new IllegalArgumentException("Снять с модерации можно только мероприятие, находящееся на модерации");
        }
        e.setStatus(EventStatus.DRAFT);
        eventRepository.save(e);
    }

    @Transactional(readOnly = true)
    public Page<EventListItem> organizerMyEvents(Long organizerId, int page, int size) {
        Specification<Event> spec = Specification.where(EventSpecifications.organizerId(organizerId));
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return eventRepository.findAll(spec, pageable).map(this::toListItem);
    }

    private EventListItem toListItem(Event e) {
        // Важно: обращение к LAZY полям здесь может потребовать fetch join в реальном проекте.
        // Для учебного MVP достаточно.
        return EventListItem.builder()
                .id(e.getId())
                .title(e.getTitle())
                .category(e.getCategory().getName())
                .city(e.getVenue().getCity().getName())
                .venue(e.getVenue().getName())
                .ageLimit(e.getAgeLimit())
                .priceMin(e.getPriceMin())
                .priceMax(e.getPriceMax())
                .status(e.getStatus().name())
                .build();
    }

    private EventDetails toDetails(Event e, List<EventSession> sessions) {
        List<EventDetails.SessionItem> s = sessions.stream()
                .map(x -> EventDetails.SessionItem.builder()
                        .id(x.getId())
                        .startTime(x.getStartTime())
                        .endTime(x.getEndTime())
                        .price(x.getPrice())
                        .seatsTotal(x.getSeatsTotal())
                        .seatsAvailable(x.getSeatsAvailable())
                        .build())
                .toList();

        return EventDetails.builder()
                .id(e.getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .category(e.getCategory().getName())
                .city(e.getVenue().getCity().getName())
                .venue(e.getVenue().getName())
                .address(e.getVenue().getAddress())
                .ageLimit(e.getAgeLimit())
                .priceMin(e.getPriceMin())
                .priceMax(e.getPriceMax())
                .status(e.getStatus().name())
                .sessions(s)
                .build();
    }
}
