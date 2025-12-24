package ru.university.culturalevents.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.culturalevents.dto.catalog.*;
import ru.university.culturalevents.model.*;
import ru.university.culturalevents.repo.*;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final CityRepository cityRepository;
    private final CategoryRepository categoryRepository;
    private final VenueRepository venueRepository;
    private final UserRepository userRepository;

    // --- Public lists ---

    @Transactional(readOnly = true)
    public List<CityDto> listCities() {
        return cityRepository.findAll(Sort.by("name")).stream()
                .map(c -> CityDto.builder().id(c.getId()).name(c.getName()).build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listCategories() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(c -> CategoryDto.builder().id(c.getId()).name(c.getName()).build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VenueDto> listVenues(Long cityId) {
        List<Venue> venues;
        if (cityId == null) {
            venues = venueRepository.findAll(Sort.by("name"));
        } else {
            venues = venueRepository.findByCityId(cityId, Sort.by("name"));
        }

        return venues.stream().map(this::toVenueDto).toList();
    }

    // --- Admin CRUD: cities ---

    @Transactional
    public Long adminCreateCity(NameUpsertRequest req) {
        City c = City.builder().name(req.getName()).build();
        return cityRepository.save(c).getId();
    }

    @Transactional
    public void adminUpdateCity(Long id, NameUpsertRequest req) {
        City c = cityRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Город не найден"));
        c.setName(req.getName());
        cityRepository.save(c);
    }

    @Transactional
    public void adminDeleteCity(Long id) {
        if (!cityRepository.existsById(id)) throw new IllegalArgumentException("Город не найден");
        cityRepository.deleteById(id);
    }

    // --- Admin CRUD: categories ---

    @Transactional
    public Long adminCreateCategory(NameUpsertRequest req) {
        Category c = Category.builder().name(req.getName()).build();
        return categoryRepository.save(c).getId();
    }

    @Transactional
    public void adminUpdateCategory(Long id, NameUpsertRequest req) {
        Category c = categoryRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));
        c.setName(req.getName());
        categoryRepository.save(c);
    }

    @Transactional
    public void adminDeleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) throw new IllegalArgumentException("Категория не найдена");
        categoryRepository.deleteById(id);
    }

    // --- Admin CRUD: venues ---

    @Transactional
    public Long adminCreateVenue(VenueUpsertRequest req) {
        City city = cityRepository.findById(req.getCityId())
                .orElseThrow(() -> new IllegalArgumentException("Город не найден"));

        User owner = null;
        if (req.getOwnerUserId() != null) {
            owner = userRepository.findById(req.getOwnerUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Владелец площадки не найден"));
        }

        Venue v = Venue.builder()
                .name(req.getName())
                .city(city)
                .address(req.getAddress())
                .description(req.getDescription())
                .capacity(req.getCapacity())
                .ownerUser(owner)
                .build();

        return venueRepository.save(v).getId();
    }

    @Transactional
    public void adminUpdateVenue(Long id, VenueUpsertRequest req) {
        Venue v = venueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Площадка не найдена"));

        City city = cityRepository.findById(req.getCityId())
                .orElseThrow(() -> new IllegalArgumentException("Город не найден"));

        User owner = null;
        if (req.getOwnerUserId() != null) {
            owner = userRepository.findById(req.getOwnerUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Владелец площадки не найден"));
        }

        v.setName(req.getName());
        v.setCity(city);
        v.setAddress(req.getAddress());
        v.setDescription(req.getDescription());
        v.setCapacity(req.getCapacity());
        v.setOwnerUser(owner);
        venueRepository.save(v);
    }

    @Transactional
    public void adminDeleteVenue(Long id) {
        if (!venueRepository.existsById(id)) throw new IllegalArgumentException("Площадка не найдена");
        venueRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<VenueDto> adminListVenues(Long cityId) {
        return listVenues(cityId);
    }

    /** Получить площадку для редактирования (заполнить форму). */
    @Transactional(readOnly = true)
    public VenueUpsertRequest adminGetVenueForm(Long id) {
        Venue v = venueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Площадка не найдена"));

        VenueUpsertRequest req = new VenueUpsertRequest();
        req.setName(v.getName());
        req.setCityId(v.getCity().getId());
        req.setAddress(v.getAddress());
        req.setDescription(v.getDescription());
        req.setCapacity(v.getCapacity());
        req.setOwnerUserId(v.getOwnerUser() == null ? null : v.getOwnerUser().getId());
        return req;
    }

    private VenueDto toVenueDto(Venue v) {
        return VenueDto.builder()
                .id(v.getId())
                .name(v.getName())
                .cityId(v.getCity().getId())
                .city(v.getCity().getName())
                .address(v.getAddress())
                .capacity(v.getCapacity())
                .ownerUserId(v.getOwnerUser() == null ? null : v.getOwnerUser().getId())
                .build();
    }
}
