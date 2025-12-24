package ru.university.culturalevents.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.culturalevents.model.Favorite;
import ru.university.culturalevents.model.FavoriteId;

import java.util.List;

public interface FavoriteRepository extends JpaRepository<Favorite, FavoriteId> {
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    void deleteByUserIdAndEventId(Long userId, Long eventId);
}
