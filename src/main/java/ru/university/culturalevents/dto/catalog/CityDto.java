package ru.university.culturalevents.dto.catalog;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CityDto {
    Long id;
    String name;
}
