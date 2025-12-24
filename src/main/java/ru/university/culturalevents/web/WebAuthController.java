package ru.university.culturalevents.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.university.culturalevents.dto.AuthRegisterRequest;
import ru.university.culturalevents.service.AuthService;

@Controller
@RequiredArgsConstructor
public class WebAuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        if (!model.containsAttribute("req")) {
            model.addAttribute("req", new AuthRegisterRequest());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @Valid @ModelAttribute("req") AuthRegisterRequest req,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.req", bindingResult);
            redirectAttributes.addFlashAttribute("req", req);
            return "redirect:/register";
        }

        try {
            authService.register(req);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("req", req);
            redirectAttributes.addFlashAttribute("registerError", ex.getMessage());
            return "redirect:/register";
        }

        return "redirect:/login?registered";
    }
}
