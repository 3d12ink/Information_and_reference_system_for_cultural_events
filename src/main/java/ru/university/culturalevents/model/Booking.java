package ru.university.culturalevents.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import ru.university.culturalevents.model.enums.BookingStatus;

import java.time.Instant;

@Entity
@Table(name="bookings")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="session_id", nullable = false)
    private EventSession session;

    @Column(name="qty", nullable = false)
    private Integer qty;

    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable = false, length = 30)
    private BookingStatus status;

    @CreationTimestamp
    @Column(name="created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
