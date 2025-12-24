package ru.university.culturalevents.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.culturalevents.dto.FavoriteItem;
import ru.university.culturalevents.model.*;
import ru.university.culturalevents.repo.EventRepository;
import ru.university.culturalevents.repo.FavoriteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final EventRepository eventRepository;

    @Transactional
    public void addFavorite(Long userId, Long eventId) {
        if (favoriteRepository.existsByUserIdAndEventId(userId, eventId)) return;

        Event e = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Мероприятие не найдено"));

        Favorite f = Favorite.builder()
                .id(FavoriteId.builder().userId(userId).eventId(eventId).build())
                .user(User.builder().id(userId).build())
                .event(e)
                .build();

        favoriteRepository.save(f);
    }

    @Transactional
    public void removeFavorite(Long userId, Long eventId) {
        favoriteRepository.deleteByUserIdAndEventId(userId, eventId);
    }

    @Transactional(readOnly = true)
    public List<FavoriteItem> listFavorites(Long userId) {
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(f -> FavoriteItem.builder()
                        .eventId(f.getEvent().getId())
                        .eventTitle(f.getEvent().getTitle())
                        .createdAt(f.getCreatedAt())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(Long userId, Long eventId) {
        return favoriteRepository.existsByUserIdAndEventId(userId, eventId);
    }
}
