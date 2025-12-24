package ru.university.culturalevents.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.culturalevents.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> { }
