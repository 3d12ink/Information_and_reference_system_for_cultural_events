package ru.university.culturalevents.web;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice(basePackages = "ru.university.culturalevents.web")
public class WebExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, SecurityException.class})
    public String handleKnown(RuntimeException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleOther(Exception ex, Model model) {
        model.addAttribute("message", "Произошла ошибка: " + ex.getMessage());
        return "error";
    }
}
