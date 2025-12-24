package ru.university.culturalevents.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EventDetails {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String city;
    private String venue;
    private String address;
    private Integer ageLimit;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String status;
    private List<SessionItem> sessions;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class SessionItem {
        private Long id;
        private Instant startTime;
        private Instant endTime;
        private BigDecimal price;
        private Integer seatsTotal;
        private Integer seatsAvailable;
    }
}
