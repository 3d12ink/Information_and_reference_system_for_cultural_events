package ru.university.culturalevents.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter @Setter
public class EventSessionCreateRequest {
    @NotNull
    private Instant startTime;

    private Instant endTime;

    private BigDecimal price;

    private Integer seatsTotal;

    private Integer seatsAvailable;
}
