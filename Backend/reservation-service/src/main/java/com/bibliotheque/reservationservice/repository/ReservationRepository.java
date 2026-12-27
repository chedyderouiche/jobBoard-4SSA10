package com.bibliotheque.reservationservice.repository;

import com.bibliotheque.reservationservice.entity.Reservation;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ReservationRepository extends CrudRepository<Reservation, String> {

    List<Reservation> findByUserId(Long userId);

    List<Reservation> findByWaitingListId(String waitingListId);
}
