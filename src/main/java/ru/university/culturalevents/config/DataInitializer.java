package ru.university.culturalevents.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.university.culturalevents.model.Role;
import ru.university.culturalevents.model.User;
import ru.university.culturalevents.model.*;
import ru.university.culturalevents.model.enums.EventStatus;
import ru.university.culturalevents.model.enums.UserStatus;
import ru.university.culturalevents.repo.RoleRepository;
import ru.university.culturalevents.repo.UserRepository;
import ru.university.culturalevents.repo.CityRepository;
import ru.university.culturalevents.repo.CategoryRepository;
import ru.university.culturalevents.repo.VenueRepository;
import ru.university.culturalevents.repo.EventRepository;
import ru.university.culturalevents.repo.EventSessionRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final CityRepository cityRepository;
    private final CategoryRepository categoryRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final EventSessionRepository sessionRepository;

    @Value("${app.demo-data.enabled:true}")
    private boolean demoDataEnabled;

    @Override
    @Transactional
    public void run(String... args) {
        ensureRole("USER");
        ensureRole("ORGANIZER");
        ensureRole("ADMIN");

        // Учебный admin по умолчанию (для защиты курсовой удобно).
        String adminEmail = "admin@local";
        if (!userRepository.existsByEmail(adminEmail)) {
            Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
            User admin = User.builder()
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode("admin"))
                    .fullName("Администратор")
                    .status(UserStatus.ACTIVE)
                    .roles(Set.of(adminRole))
                    .build();
            userRepository.save(admin);
        }

        // Демонстрационные данные (удобно для защиты): создаём только если включено и база пустая по справочникам.
        if (demoDataEnabled) {
            seedDemoData();
        }
    }

    private void seedDemoData() {
        // Если уже есть города/категории — считаем, что данные уже заведены.
        if (cityRepository.count() > 0 || categoryRepository.count() > 0 || venueRepository.count() > 0) {
            return;
        }

        Role userRole = roleRepository.findByName("USER").orElseThrow();
        Role orgRole = roleRepository.findByName("ORGANIZER").orElseThrow();

        // Создаём тестового организатора и пользователя
        User organizer = userRepository.findByEmail("organizer@local").orElseGet(() -> userRepository.save(
                User.builder()
                        .email("organizer@local")
                        .passwordHash(passwordEncoder.encode("organizer"))
                        .fullName("Организатор")
                        .status(UserStatus.ACTIVE)
                        .roles(Set.of(orgRole))
                        .build()
        ));

        userRepository.findByEmail("user@local").orElseGet(() -> userRepository.save(
                User.builder()
                        .email("user@local")
                        .passwordHash(passwordEncoder.encode("user"))
                        .fullName("Пользователь")
                        .status(UserStatus.ACTIVE)
                        .roles(Set.of(userRole))
                        .build()
        ));

        // Справочники
        City moscow = cityRepository.save(City.builder().name("Москва").build());
        City spb = cityRepository.save(City.builder().name("Санкт-Петербург").build());

        Category concert = categoryRepository.save(Category.builder().name("Концерт").build());
        Category theatre = categoryRepository.save(Category.builder().name("Театр").build());
        Category exhibition = categoryRepository.save(Category.builder().name("Выставка").build());

        Venue v1 = venueRepository.save(Venue.builder()
                .name("ДК " + "Маяк")
                .city(moscow)
                .address("ул. Примерная, 1")
                .description("Культурный центр и концертная площадка")
                .capacity(600)
                .ownerUser(organizer)
                .build());

        Venue v2 = venueRepository.save(Venue.builder()
                .name("Галерея " + "Север")
                .city(spb)
                .address("наб. Примерная, 10")
                .description("Выставочное пространство")
                .capacity(250)
                .ownerUser(organizer)
                .build());

        // Мероприятия
        Event e1 = eventRepository.save(Event.builder()
                .title("Большой зимний концерт")
                .description("Музыка, свет, живой звук. Учебное демо-мероприятие.")
                .category(concert)
                .venue(v1)
                .organizer(organizer)
                .ageLimit(6)
                .priceMin(new BigDecimal("1200.00"))
                .priceMax(new BigDecimal("2500.00"))
                .status(EventStatus.PUBLISHED)
                .build());

        Event e2 = eventRepository.save(Event.builder()
                .title("Современная выставка: формы и смыслы")
                .description("Экспозиция современных художников. Учебное демо-мероприятие.")
                .category(exhibition)
                .venue(v2)
                .organizer(organizer)
                .ageLimit(12)
                .priceMin(new BigDecimal("500.00"))
                .priceMax(new BigDecimal("800.00"))
                .status(EventStatus.PUBLISHED)
                .build());

        // Сеансы: сегодня + ближайшие дни
        Instant now = Instant.now();
        sessionRepository.save(EventSession.builder()
                .event(e1)
                .startTime(now.plus(3, ChronoUnit.DAYS))
                .endTime(now.plus(3, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS))
                .price(new BigDecimal("1800.00"))
                .seatsTotal(600)
                .seatsAvailable(600)
                .build());

        sessionRepository.save(EventSession.builder()
                .event(e1)
                .startTime(now.plus(10, ChronoUnit.DAYS))
                .endTime(now.plus(10, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS))
                .price(new BigDecimal("2000.00"))
                .seatsTotal(600)
                .seatsAvailable(600)
                .build());

        sessionRepository.save(EventSession.builder()
                .event(e2)
                .startTime(now.plus(1, ChronoUnit.DAYS))
                .endTime(now.plus(1, ChronoUnit.DAYS).plus(3, ChronoUnit.HOURS))
                .price(new BigDecimal("600.00"))
                .seatsTotal(250)
                .seatsAvailable(250)
                .build());
    }

    private void ensureRole(String name) {
        roleRepository.findByName(name).orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }
}
