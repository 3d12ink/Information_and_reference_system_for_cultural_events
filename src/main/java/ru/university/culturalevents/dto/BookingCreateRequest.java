package ru.university.culturalevents.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class BookingCreateRequest {

    @NotNull
    private Long sessionId;

    @NotNull
    @Min(1)
    private Integer qty;
}
