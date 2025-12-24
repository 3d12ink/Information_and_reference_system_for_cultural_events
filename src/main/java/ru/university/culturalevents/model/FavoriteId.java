package ru.university.culturalevents.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FavoriteId implements Serializable {

    @Column(name="user_id")
    private Long userId;

    @Column(name="event_id")
    private Long eventId;
}
