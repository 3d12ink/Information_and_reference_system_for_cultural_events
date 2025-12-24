package ru.university.culturalevents.dto;

import lombok.*;

import java.time.Instant;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BookingItem {
    private Long id;
    private Long sessionId;
    private Long eventId;
    private String eventTitle;
    private Integer qty;
    private String status;
    private Instant createdAt;
}
