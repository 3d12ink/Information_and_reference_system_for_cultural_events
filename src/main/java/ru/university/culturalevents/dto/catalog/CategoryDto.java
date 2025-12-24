package ru.university.culturalevents.dto.catalog;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CategoryDto {
    Long id;
    String name;
}
