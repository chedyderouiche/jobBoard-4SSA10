package com.bibliotheque.reservationservice.entity;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;

/**
 * Reservation stockee dans Redis (un hash par reservation).
 * Une file d'attente par livre (bookId) : position = rang dans la file.
 */
@RedisHash("reservation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    private String id;

    @NotNull
    @Indexed
    private Long userId;

    @NotNull
    @Indexed
    private Long bookId;

    private LocalDateTime reservationDate;
    private Integer position;
    private ReservationStatus status;
}
