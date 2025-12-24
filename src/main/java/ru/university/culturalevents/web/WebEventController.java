package ru.university.culturalevents.web;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import ru.university.culturalevents.dto.EventDetails;
import ru.university.culturalevents.dto.EventListItem;
import ru.university.culturalevents.security.AppUserDetails;
import ru.university.culturalevents.service.CatalogService;
import ru.university.culturalevents.service.EventService;
import ru.university.culturalevents.service.FavoriteService;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class WebEventController {

    private final EventService eventService;
    private final CatalogService catalogService;
    private final FavoriteService favoriteService;

    @GetMapping("/events")
    public String list(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "cityId", required = false) Long cityId,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "venueId", required = false) Long venueId,
            @RequestParam(value = "priceMin", required = false) BigDecimal priceMin,
            @RequestParam(value = "priceMax", required = false) BigDecimal priceMax,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model
    ) {
        Page<EventListItem> events = eventService.publicSearch(q, cityId, categoryId, venueId, priceMin, priceMax, page, size);

        model.addAttribute("events", events);
        model.addAttribute("q", q);
        model.addAttribute("cityId", cityId);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("venueId", venueId);
        model.addAttribute("priceMin", priceMin);
        model.addAttribute("priceMax", priceMax);
        model.addAttribute("size", size);

        model.addAttribute("cities", catalogService.listCities());
        model.addAttribute("categories", catalogService.listCategories());
        model.addAttribute("venues", catalogService.listVenues(cityId));

        return "events/list";
    }

    @GetMapping("/events/{id}")
    public String details(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal AppUserDetails user,
            Model model
    ) {
        EventDetails event = eventService.publicGetDetails(id);
        model.addAttribute("event", event);

        boolean isFavorite = false;
        if (user != null && user.hasRole("USER")) {
            isFavorite = favoriteService.isFavorite(user.getId(), id);
        }
        model.addAttribute("isFavorite", isFavorite);

        return "events/details";
    }
}
