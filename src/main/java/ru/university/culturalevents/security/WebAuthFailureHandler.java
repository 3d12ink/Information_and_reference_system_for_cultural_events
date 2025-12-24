package ru.university.culturalevents.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.io.IOException;

/**
 * Показывает пользователю понятную причину отказа во входе.
 *
 * Для статуса BLOCKED в AppUserDetails возвращаются:
 * - isAccountNonLocked() == false
 * - isEnabled() == false
 * В результате Spring Security выбрасывает LockedException или DisabledException.
 */
public class WebAuthFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException, ServletException {

        // Для заблокированного пользователя показываем отдельное сообщение.
        if (exception instanceof LockedException || exception instanceof DisabledException) {
            response.sendRedirect(request.getContextPath() + "/login?blocked");
            return;
        }

        // По умолчанию — стандартная ошибка логина/пароля.
        response.sendRedirect(request.getContextPath() + "/login?error");
    }
}
