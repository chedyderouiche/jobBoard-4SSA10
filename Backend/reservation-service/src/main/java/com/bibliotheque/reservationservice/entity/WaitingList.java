package com.bibliotheque.reservationservice.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.LocalDateTime;

/**
 * File d'attente d'un livre (une seule par livre).
 * Relation 1-N avec Reservation : chaque reservation porte le waitingListId de sa file.
 * (Redis n'a pas de JPA, donc pas de @OneToMany : la relation passe par l'id, comme Book/Category.)
 */
@RedisHash("waitingList")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WaitingList {

    @Id
    private String id;

    @NotBlank
    @Indexed
    private String bookId;        // id MongoDB du livre

    private String bookTitle;     // rempli par le service (OpenFeign)

    @Min(1)
    private Integer maxSize;      // nombre maximum de reservations en attente

    private LocalDateTime createdAt;
}
