package ru.university.culturalevents.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "event_sessions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EventSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="event_id", nullable = false)
    private Event event;

    @Column(name="start_time", nullable = false)
    private Instant startTime;

    @Column(name="end_time")
    private Instant endTime;

    @Column(name="price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name="seats_total")
    private Integer seatsTotal;

    @Column(name="seats_available")
    private Integer seatsAvailable;
}
