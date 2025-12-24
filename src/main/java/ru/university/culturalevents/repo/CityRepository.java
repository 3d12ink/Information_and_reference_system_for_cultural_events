package ru.university.culturalevents.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.culturalevents.model.City;

public interface CityRepository extends JpaRepository<City, Long> { }
