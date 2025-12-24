package ru.university.culturalevents.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.culturalevents.dto.BookingCreateRequest;
import ru.university.culturalevents.dto.BookingItem;
import ru.university.culturalevents.dto.FavoriteItem;
import ru.university.culturalevents.service.BookingService;
import ru.university.culturalevents.service.FavoriteService;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final FavoriteService favoriteService;
    private final BookingService bookingService;

    @PostMapping("/favorites/{eventId}")
    public ResponseEntity<?> addFavorite(@PathVariable Long eventId) {
        Long userId = CurrentUser.principal().getId();
        favoriteService.addFavorite(userId, eventId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/favorites/{eventId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Long eventId) {
        Long userId = CurrentUser.principal().getId();
        favoriteService.removeFavorite(userId, eventId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/favorites")
    public List<FavoriteItem> favorites() {
        Long userId = CurrentUser.principal().getId();
        return favoriteService.listFavorites(userId);
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingCreateRequest req) {
        Long userId = CurrentUser.principal().getId();
        Long id = bookingService.createBooking(userId, req);
        return ResponseEntity.ok(id);
    }

    @GetMapping("/bookings")
    public List<BookingItem> myBookings() {
        Long userId = CurrentUser.principal().getId();
        return bookingService.myBookings(userId);
    }
}
