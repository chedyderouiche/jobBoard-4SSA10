package com.bibliotheque.reservationservice.entity;

import jakarta.validation.constraints.NotBlank;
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
 * Relation N-1 avec WaitingList : position = rang dans la file du livre.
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

    @NotBlank
    @Indexed
    private String bookId;          // id MongoDB du livre (String)

    @Indexed
    private String waitingListId;   // reference vers WaitingList.id

    private LocalDateTime reservationDate;
    private Integer position;       // null quand la reservation n'est plus en attente
    private ReservationStatus status;
}
