package ru.university.culturalevents.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Универсальный запрос для сущностей со строковым названием (города, категории). */
@Getter
@Setter
public class NameUpsertRequest {
    @NotBlank
    @Size(max = 255)
    private String name;
}
