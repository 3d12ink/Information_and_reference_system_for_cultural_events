package ru.university.culturalevents.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.university.culturalevents.dto.catalog.CategoryDto;
import ru.university.culturalevents.dto.catalog.CityDto;
import ru.university.culturalevents.dto.catalog.VenueDto;
import ru.university.culturalevents.service.CatalogService;

import java.util.List;

/**
 * Публичные справочники для формирования фильтров на клиенте.
 */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicCatalogController {

    private final CatalogService catalogService;

    @GetMapping("/cities")
    public List<CityDto> cities() {
        return catalogService.listCities();
    }

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return catalogService.listCategories();
    }

    @GetMapping("/venues")
    public List<VenueDto> venues(@RequestParam(required = false) Long cityId) {
        return catalogService.listVenues(cityId);
    }
}
