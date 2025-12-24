package ru.university.culturalevents.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.culturalevents.dto.EventListItem;
import ru.university.culturalevents.dto.admin.AdminUserItem;
import ru.university.culturalevents.model.Event;
import ru.university.culturalevents.model.Role;
import ru.university.culturalevents.model.User;
import ru.university.culturalevents.model.enums.EventStatus;
import ru.university.culturalevents.model.enums.UserStatus;
import ru.university.culturalevents.repo.RoleRepository;
import ru.university.culturalevents.repo.EventRepository;
import ru.university.culturalevents.repo.UserRepository;
import ru.university.culturalevents.service.spec.EventSpecifications;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public Page<EventListItem> listModerationQueue(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return eventRepository.findAll(
                EventSpecifications.hasStatus(EventStatus.ON_MODERATION),
                pageable
        ).map(e -> EventListItem.builder()
                .id(e.getId())
                .title(e.getTitle())
                .category(e.getCategory().getName())
                .city(e.getVenue().getCity().getName())
                .venue(e.getVenue().getName())
                .ageLimit(e.getAgeLimit())
                .priceMin(e.getPriceMin())
                .priceMax(e.getPriceMax())
                .status(e.getStatus().name())
                .build());
    }

    @Transactional
    public void setEventStatus(Long eventId, EventStatus status) {
        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));

        // Простые правила модерации
        // - публиковать можно только из ON_MODERATION
        // - вернуть в DRAFT можно только из ON_MODERATION
        // - архивировать можно из любого состояния
        if (status == EventStatus.PUBLISHED && e.getStatus() != EventStatus.ON_MODERATION) {
            throw new IllegalArgumentException("Опубликовать можно только мероприятие, находящееся на модерации");
        }
        if (status == EventStatus.DRAFT && e.getStatus() != EventStatus.ON_MODERATION) {
            throw new IllegalArgumentException("Вернуть в черновик можно только из состояния 'на модерации'");
        }

        e.setStatus(status);
        eventRepository.save(e);
    }

    @Transactional(readOnly = true)
    public List<AdminUserItem> listUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(u -> AdminUserItem.builder()
                        .id(u.getId())
                        .email(u.getEmail())
                        .fullName(u.getFullName())
                        .phone(u.getPhone())
                        .status(u.getStatus().name())
                        .createdAt(u.getCreatedAt())
                        .roles(u.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet()))
                        .build())
                .toList();
    }

    @Transactional
    public void setUserStatus(Long userId, UserStatus status) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        u.setStatus(status);
        userRepository.save(u);
    }

    @Transactional
    public void setUserRoles(Long userId, List<String> roles) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("Нужно указать хотя бы одну роль");
        }

        var roleEntities = roles.stream()
                .map(r -> r.startsWith("ROLE_") ? r.substring(5) : r)
                .map(name -> roleRepository.findByName(name)
                        .orElseThrow(() -> new IllegalArgumentException("Роль не найдена: " + name)))
                .collect(java.util.stream.Collectors.toSet());

        u.setRoles(roleEntities);
        userRepository.save(u);
    }
}
