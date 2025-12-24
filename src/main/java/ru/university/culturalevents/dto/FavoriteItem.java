package ru.university.culturalevents.dto;

import lombok.*;

import java.time.Instant;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FavoriteItem {
    private Long eventId;
    private String eventTitle;
    private Instant createdAt;
}
