package ru.university.culturalevents.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.university.culturalevents.dto.EventListItem;
import ru.university.culturalevents.dto.catalog.NameUpsertRequest;
import ru.university.culturalevents.dto.catalog.VenueUpsertRequest;
import ru.university.culturalevents.model.enums.EventStatus;
import ru.university.culturalevents.model.enums.UserStatus;
import ru.university.culturalevents.service.AdminService;
import ru.university.culturalevents.service.CatalogService;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class WebAdminController {

    private final AdminService adminService;
    private final CatalogService catalogService;

    @GetMapping
    public String root() {
        return "redirect:/admin/moderation";
    }

    @GetMapping("/moderation")
    public String moderationQueue(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model
    ) {
        Page<EventListItem> queue = adminService.listModerationQueue(page, size);
        model.addAttribute("queue", queue);
        model.addAttribute("size", size);
        model.addAttribute("statuses", new String[]{"PUBLISHED", "DRAFT", "ARCHIVED"});
        return "admin/moderation";
    }

    @PostMapping("/events/{eventId}/status")
    public String setEventStatus(
            @PathVariable Long eventId,
            @RequestParam("status") String status,
            RedirectAttributes ra
    ) {
        try {
            adminService.setEventStatus(eventId, EventStatus.valueOf(status));
            ra.addFlashAttribute("message", "Статус обновлён");
        } catch (Exception ex) {
            ra.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/moderation";
    }

    // --- Cities ---

    @GetMapping("/cities")
    public String cities(Model model) {
        model.addAttribute("items", catalogService.listCities());
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new NameUpsertRequest());
        }
        return "admin/cities";
    }

    @PostMapping("/cities")
    public String createCity(
            @Valid @ModelAttribute("form") NameUpsertRequest form,
            BindingResult bindingResult,
            RedirectAttributes ra
    ) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", bindingResult);
            ra.addFlashAttribute("form", form);
            return "redirect:/admin/cities";
        }
        catalogService.adminCreateCity(form);
        ra.addFlashAttribute("message", "Город добавлен");
        return "redirect:/admin/cities";
    }

    @PostMapping("/cities/{id}")
    public String updateCity(
            @PathVariable Long id,
            @RequestParam("name") String name,
            RedirectAttributes ra
    ) {
        NameUpsertRequest req = new NameUpsertRequest();
        req.setName(name);
        catalogService.adminUpdateCity(id, req);
        ra.addFlashAttribute("message", "Город обновлён");
        return "redirect:/admin/cities";
    }

    @PostMapping("/cities/{id}/delete")
    public String deleteCity(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.adminDeleteCity(id);
        ra.addFlashAttribute("message", "Город удалён");
        return "redirect:/admin/cities";
    }

    // --- Categories ---

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("items", catalogService.listCategories());
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new NameUpsertRequest());
        }
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String createCategory(
            @Valid @ModelAttribute("form") NameUpsertRequest form,
            BindingResult bindingResult,
            RedirectAttributes ra
    ) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.form", bindingResult);
            ra.addFlashAttribute("form", form);
            return "redirect:/admin/categories";
        }
        catalogService.adminCreateCategory(form);
        ra.addFlashAttribute("message", "Категория добавлена");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}")
    public String updateCategory(
            @PathVariable Long id,
            @RequestParam("name") String name,
            RedirectAttributes ra
    ) {
        NameUpsertRequest req = new NameUpsertRequest();
        req.setName(name);
        catalogService.adminUpdateCategory(id, req);
        ra.addFlashAttribute("message", "Категория обновлена");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.adminDeleteCategory(id);
        ra.addFlashAttribute("message", "Категория удалена");
        return "redirect:/admin/categories";
    }

    // --- Users ---

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", adminService.listUsers());
        model.addAttribute("statusOptions", new String[]{"ACTIVE", "BLOCKED"});
        model.addAttribute("roleOptions", new String[]{"USER", "ORGANIZER", "ADMIN"});
        return "admin/users";
    }

    @PostMapping("/users/{userId}/status")
    public String setUserStatus(
            @PathVariable Long userId,
            @RequestParam("status") String status,
            RedirectAttributes ra
    ) {
        try {
            adminService.setUserStatus(userId, UserStatus.valueOf(status));
            ra.addFlashAttribute("message", "Статус пользователя обновлён");
        } catch (Exception ex) {
            ra.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{userId}/roles")
    public String setUserRoles(
            @PathVariable Long userId,
            @RequestParam(value = "roles", required = false) java.util.List<String> roles,
            RedirectAttributes ra
    ) {
        try {
            adminService.setUserRoles(userId, roles);
            ra.addFlashAttribute("message", "Роли пользователя обновлены");
        } catch (Exception ex) {
            ra.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    // --- Venues ---

    @GetMapping("/venues")
    public String venues(
            @RequestParam(value = "cityId", required = false) Long cityId,
            Model model
    ) {
        model.addAttribute("items", catalogService.adminListVenues(cityId));
        model.addAttribute("cities", catalogService.listCities());
        model.addAttribute("cityId", cityId);
        return "admin/venues";
    }

    @GetMapping("/venues/new")
    public String venueNew(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new VenueUpsertRequest());
        }
        model.addAttribute("cities", catalogService.listCities());
        model.addAttribute("mode", "create");
        model.addAttribute("action", "/admin/venues/new");
        return "admin/venue_form";
    }

    @PostMapping("/venues/new")
    public String venueCreate(
            @Valid @ModelAttribute("form") VenueUpsertRequest form,
            BindingResult bindingResult,
            RedirectAttributes ra,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("cities", catalogService.listCities());
            model.addAttribute("mode", "create");
            model.addAttribute("action", "/admin/venues/new");
            return "admin/venue_form";
        }
        catalogService.adminCreateVenue(form);
        ra.addFlashAttribute("message", "Площадка добавлена");
        return "redirect:/admin/venues";
    }

    @GetMapping("/venues/{id}/edit")
    public String venueEdit(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", catalogService.adminGetVenueForm(id));
        }
        model.addAttribute("cities", catalogService.listCities());
        model.addAttribute("mode", "edit");
        model.addAttribute("venueId", id);
        model.addAttribute("action", "/admin/venues/" + id + "/edit");
        return "admin/venue_form";
    }

    @PostMapping("/venues/{id}/edit")
    public String venueUpdate(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") VenueUpsertRequest form,
            BindingResult bindingResult,
            RedirectAttributes ra,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("cities", catalogService.listCities());
            model.addAttribute("mode", "edit");
            model.addAttribute("venueId", id);
            model.addAttribute("action", "/admin/venues/" + id + "/edit");
            return "admin/venue_form";
        }
        catalogService.adminUpdateVenue(id, form);
        ra.addFlashAttribute("message", "Площадка обновлена");
        return "redirect:/admin/venues";
    }

    @PostMapping("/venues/{id}/delete")
    public String venueDelete(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.adminDeleteVenue(id);
        ra.addFlashAttribute("message", "Площадка удалена");
        return "redirect:/admin/venues";
    }
}
