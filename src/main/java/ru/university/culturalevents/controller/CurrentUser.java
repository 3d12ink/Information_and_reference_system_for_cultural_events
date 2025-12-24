package ru.university.culturalevents.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.university.culturalevents.security.AppUserDetails;

public class CurrentUser {
    public static AppUserDetails principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object p = auth.getPrincipal();
        if (p instanceof AppUserDetails d) return d;
        throw new IllegalStateException("No authenticated user");
    }
}
