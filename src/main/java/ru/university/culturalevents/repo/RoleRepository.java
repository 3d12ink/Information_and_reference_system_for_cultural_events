package ru.university.culturalevents.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.culturalevents.model.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
