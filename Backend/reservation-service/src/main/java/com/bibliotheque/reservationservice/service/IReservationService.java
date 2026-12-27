package com.bibliotheque.reservationservice.service;

import com.bibliotheque.reservationservice.entity.Reservation;

import java.util.List;

public interface IReservationService {

    Reservation ajouterReservation(Reservation reservation);
    List<Reservation> afficherAllReservations();
    Reservation afficherReservationById(String id);
    List<Reservation> afficherReservationsByUser(Long userId);
    List<Reservation> afficherReservationsByFile(String waitingListId);
    Reservation attribuerAuSuivant(String waitingListId);
    void annulerReservation(String id);
}
