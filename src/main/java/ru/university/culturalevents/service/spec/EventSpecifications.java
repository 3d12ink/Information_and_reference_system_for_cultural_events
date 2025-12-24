package ru.university.culturalevents.service.spec;

import org.springframework.data.jpa.domain.Specification;
import ru.university.culturalevents.model.Event;
import ru.university.culturalevents.model.enums.EventStatus;

import java.math.BigDecimal;

public class EventSpecifications {

    public static Specification<Event> hasStatus(EventStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Event> titleOrDescriptionLike(String q) {
        return (root, query, cb) -> {
            String like = "%" + q.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), like),
                    cb.like(cb.lower(root.get("description")), like)
            );
        };
    }

    public static Specification<Event> hasCityId(Long cityId) {
        return (root, query, cb) -> cb.equal(root.get("venue").get("city").get("id"), cityId);
    }

    public static Specification<Event> hasCategoryId(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Event> hasVenueId(Long venueId) {
        return (root, query, cb) -> cb.equal(root.get("venue").get("id"), venueId);
    }

    public static Specification<Event> priceMinGte(BigDecimal min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("priceMin"), min);
    }

    public static Specification<Event> priceMaxLte(BigDecimal max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("priceMax"), max);
    }

    public static Specification<Event> organizerId(Long organizerId) {
        return (root, query, cb) -> cb.equal(root.get("organizer").get("id"), organizerId);
    }
}
