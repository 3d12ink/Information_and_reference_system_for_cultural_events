package ru.university.culturalevents.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import ru.university.culturalevents.model.enums.EventStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "events")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="title", nullable = false, length = 255)
    private String title;

    @Column(name="description", nullable = false, columnDefinition = "text")
    private String description;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="category_id", nullable = false)
    private Category category;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="venue_id", nullable = false)
    private Venue venue;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="organizer_user_id", nullable = false)
    private User organizer;

    @Column(name="age_limit")
    private Integer ageLimit;

    @Column(name="price_min", precision = 10, scale = 2)
    private BigDecimal priceMin;

    @Column(name="price_max", precision = 10, scale = 2)
    private BigDecimal priceMax;

    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable = false, length = 30)
    private EventStatus status;

    @CreationTimestamp
    @Column(name="created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name="updated_at", nullable = false)
    private Instant updatedAt;
}
