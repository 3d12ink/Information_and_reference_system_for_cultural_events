package ru.university.culturalevents.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.university.culturalevents.dto.AuthRegisterRequest;
import ru.university.culturalevents.model.Role;
import ru.university.culturalevents.model.User;
import ru.university.culturalevents.model.enums.UserStatus;
import ru.university.culturalevents.repo.RoleRepository;
import ru.university.culturalevents.repo.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(AuthRegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Роль USER не найдена"));

        User user = User.builder()
                .email(req.getEmail().toLowerCase())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .phone(req.getPhone())
                .status(UserStatus.ACTIVE)
                .build();

        user.getRoles().add(userRole);
        userRepository.save(user);
    }
}
