package ru.university.culturalevents.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.culturalevents.model.Booking;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
}
