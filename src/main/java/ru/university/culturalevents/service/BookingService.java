package ru.university.culturalevents.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.culturalevents.dto.BookingCreateRequest;
import ru.university.culturalevents.dto.BookingItem;
import ru.university.culturalevents.model.*;
import ru.university.culturalevents.model.enums.BookingStatus;
import ru.university.culturalevents.repo.BookingRepository;
import ru.university.culturalevents.repo.EventSessionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventSessionRepository sessionRepository;

    @Transactional
    public Long createBooking(Long userId, BookingCreateRequest req) {
        EventSession s = sessionRepository.findById(req.getSessionId())
                .orElseThrow(() -> new IllegalArgumentException("Сеанс не найден"));

        // Простая проверка мест (если включены поля seatsAvailable)
        if (s.getSeatsAvailable() != null && req.getQty() != null) {
            if (s.getSeatsAvailable() < req.getQty()) {
                throw new IllegalArgumentException("Недостаточно свободных мест");
            }
            s.setSeatsAvailable(s.getSeatsAvailable() - req.getQty());
        }

        Booking b = Booking.builder()
                .user(User.builder().id(userId).build())
                .session(s)
                .qty(req.getQty())
                .status(BookingStatus.CREATED)
                .build();

        return bookingRepository.save(b).getId();
    }

    @Transactional(readOnly = true)
    public List<BookingItem> myBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(b -> BookingItem.builder()
                        .id(b.getId())
                        .sessionId(b.getSession().getId())
                        .eventId(b.getSession().getEvent().getId())
                        .eventTitle(b.getSession().getEvent().getTitle())
                        .qty(b.getQty())
                        .status(b.getStatus().name())
                        .createdAt(b.getCreatedAt())
                        .build())
                .toList();
    }
}
