package ru.university.culturalevents.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "venues")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="name", nullable = false, length = 255)
    private String name;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="city_id", nullable = false)
    private City city;

    @Column(name="address", nullable = false, length = 255)
    private String address;

    @Column(name="description", columnDefinition = "text")
    private String description;

    @Column(name="capacity")
    private Integer capacity;

    /** Владелец площадки (организатор), опционально */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="owner_user_id")
    private User ownerUser;
}
