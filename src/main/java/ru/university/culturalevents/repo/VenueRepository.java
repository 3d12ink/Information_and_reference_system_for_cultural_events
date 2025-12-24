package ru.university.culturalevents.repo;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.culturalevents.model.Venue;

import java.util.List;

public interface VenueRepository extends JpaRepository<Venue, Long> {
    List<Venue> findByCityId(Long cityId, Sort sort);
}

