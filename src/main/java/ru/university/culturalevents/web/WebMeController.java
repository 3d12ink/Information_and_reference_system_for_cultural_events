package ru.university.culturalevents.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.university.culturalevents.dto.BookingCreateRequest;
import ru.university.culturalevents.security.AppUserDetails;
import ru.university.culturalevents.service.BookingService;
import ru.university.culturalevents.service.FavoriteService;

@Controller
@RequiredArgsConstructor
public class WebMeController {

    private final FavoriteService favoriteService;
    private final BookingService bookingService;

    @GetMapping("/me/favorites")
    public String favorites(@AuthenticationPrincipal AppUserDetails user, Model model) {
        model.addAttribute("favorites", favoriteService.listFavorites(user.getId()));
        return "me/favorites";
    }

    @PostMapping("/me/favorites/{eventId}")
    public String addFavorite(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long eventId,
            RedirectAttributes ra
    ) {
        favoriteService.addFavorite(user.getId(), eventId);
        ra.addFlashAttribute("message", "Добавлено в избранное");
        return "redirect:/events/" + eventId;
    }

    @PostMapping("/me/favorites/{eventId}/delete")
    public String removeFavorite(
            @AuthenticationPrincipal AppUserDetails user,
            @PathVariable Long eventId,
            RedirectAttributes ra
    ) {
        favoriteService.removeFavorite(user.getId(), eventId);
        ra.addFlashAttribute("message", "Удалено из избранного");
        return "redirect:/me/favorites";
    }

    @GetMapping("/me/bookings")
    public String bookings(@AuthenticationPrincipal AppUserDetails user, Model model) {
        model.addAttribute("bookings", bookingService.myBookings(user.getId()));
        return "me/bookings";
    }

    @PostMapping("/me/bookings")
    public String createBooking(
            @AuthenticationPrincipal AppUserDetails user,
            @Valid @ModelAttribute("booking") BookingCreateRequest booking,
            BindingResult bindingResult,
            @org.springframework.web.bind.annotation.RequestParam("eventId") Long eventId,
            RedirectAttributes ra
    ) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("message", "Проверьте корректность введённых данных");
            return "redirect:/events/" + eventId;
        }

        try {
            bookingService.createBooking(user.getId(), booking);
            ra.addFlashAttribute("message", "Заявка создана");
            return "redirect:/me/bookings";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("message", ex.getMessage());
            return "redirect:/events/" + eventId;
        }
    }
}
