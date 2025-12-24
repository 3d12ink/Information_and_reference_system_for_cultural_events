package ru.university.culturalevents.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VenueUpsertRequest {

    @NotBlank
    @Size(max = 255)
    private String name;

    @NotNull
    private Long cityId;

    @NotBlank
    @Size(max = 255)
    private String address;

    private String description;

    private Integer capacity;

    /** Владелец площадки (организатор) — опционально */
    private Long ownerUserId;
}
