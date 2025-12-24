package ru.university.culturalevents.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.culturalevents.model.EventSession;

import java.util.List;

public interface EventSessionRepository extends JpaRepository<EventSession, Long> {
    List<EventSession> findByEventIdOrderByStartTimeAsc(Long eventId);
}
