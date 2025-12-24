package ru.university.culturalevents.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.university.culturalevents.dto.catalog.*;
import ru.university.culturalevents.service.CatalogService;

import java.util.List;

/**
 * Администрирование справочников: города, категории, площадки.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCatalogController {

    private final CatalogService catalogService;

    // --- Cities ---
    @GetMapping("/cities")
    public List<CityDto> listCities() {
        return catalogService.listCities();
    }

    @PostMapping("/cities")
    public ResponseEntity<Long> createCity(@Valid @RequestBody NameUpsertRequest req) {
        return ResponseEntity.ok(catalogService.adminCreateCity(req));
    }

    @PutMapping("/cities/{id}")
    public ResponseEntity<?> updateCity(@PathVariable Long id, @Valid @RequestBody NameUpsertRequest req) {
        catalogService.adminUpdateCity(id, req);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/cities/{id}")
    public ResponseEntity<?> deleteCity(@PathVariable Long id) {
        catalogService.adminDeleteCity(id);
        return ResponseEntity.ok().build();
    }

    // --- Categories ---
    @GetMapping("/categories")
    public List<CategoryDto> listCategories() {
        return catalogService.listCategories();
    }

    @PostMapping("/categories")
    public ResponseEntity<Long> createCategory(@Valid @RequestBody NameUpsertRequest req) {
        return ResponseEntity.ok(catalogService.adminCreateCategory(req));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @Valid @RequestBody NameUpsertRequest req) {
        catalogService.adminUpdateCategory(id, req);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        catalogService.adminDeleteCategory(id);
        return ResponseEntity.ok().build();
    }

    // --- Venues ---
    @GetMapping("/venues")
    public List<VenueDto> listVenues(@RequestParam(required = false) Long cityId) {
        return catalogService.adminListVenues(cityId);
    }

    @PostMapping("/venues")
    public ResponseEntity<Long> createVenue(@Valid @RequestBody VenueUpsertRequest req) {
        return ResponseEntity.ok(catalogService.adminCreateVenue(req));
    }

    @PutMapping("/venues/{id}")
    public ResponseEntity<?> updateVenue(@PathVariable Long id, @Valid @RequestBody VenueUpsertRequest req) {
        catalogService.adminUpdateVenue(id, req);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/venues/{id}")
    public ResponseEntity<?> deleteVenue(@PathVariable Long id) {
        catalogService.adminDeleteVenue(id);
        return ResponseEntity.ok().build();
    }
}
