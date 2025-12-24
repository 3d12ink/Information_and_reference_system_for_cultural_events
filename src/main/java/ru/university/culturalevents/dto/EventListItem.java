package ru.university.culturalevents.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EventListItem {
    private Long id;
    private String title;
    private String category;
    private String city;
    private String venue;
    private Integer ageLimit;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String status;
}
