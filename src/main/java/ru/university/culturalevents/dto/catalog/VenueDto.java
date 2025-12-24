package ru.university.culturalevents.dto.catalog;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class VenueDto {
    Long id;
    String name;
    Long cityId;
    String city;
    String address;
    Integer capacity;
    Long ownerUserId;
}
