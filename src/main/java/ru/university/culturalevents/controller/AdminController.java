package ru.university.culturalevents.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.culturalevents.dto.EventListItem;
import ru.university.culturalevents.dto.admin.AdminUserItem;
import ru.university.culturalevents.model.enums.EventStatus;
import ru.university.culturalevents.model.enums.UserStatus;
import ru.university.culturalevents.service.AdminService;

import java.util.List;

/**
 * Административные функции:
 * - модерация мероприятий (смена статусов)
 * - управление пользователями (список, блокировка, роли)
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/events/moderation")
    public Page<EventListItem> moderationQueue(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return adminService.listModerationQueue(page, size);
    }

    @PatchMapping("/events/{eventId}/status")
    public ResponseEntity<?> setStatus(@PathVariable Long eventId, @RequestParam EventStatus status) {
        adminService.setEventStatus(eventId, status);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/users")
    public List<AdminUserItem> users() {
        return adminService.listUsers();
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<?> setUserStatus(@PathVariable Long userId, @RequestParam UserStatus status) {
        adminService.setUserStatus(userId, status);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/users/{userId}/roles")
    public ResponseEntity<?> setUserRoles(@PathVariable Long userId, @RequestParam List<String> roles) {
        adminService.setUserRoles(userId, roles);
        return ResponseEntity.ok().build();
    }
}
