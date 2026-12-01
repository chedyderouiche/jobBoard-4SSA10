package com.bibliotheque.reservationservice.service;

import com.bibliotheque.reservationservice.entity.Reservation;
import com.bibliotheque.reservationservice.entity.ReservationStatus;
import com.bibliotheque.reservationservice.repository.ReservationRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@AllArgsConstructor
public class IReservationServiceImp implements IReservationService {

    private final ReservationRepository reservationRepository;

    @Override
    public Reservation ajouterReservation(Reservation reservation) {
        // TODO Phase 3 (OpenFeign) : verifier aupres de Livres que le livre existe (404)
        //      et qu'il est indisponible (availableCopies = 0, sinon 409).
        List<Reservation> file = fileAttente(reservation.getBookId());

        boolean dejaReserve = file.stream()
                .anyMatch(r -> r.getUserId().equals(reservation.getUserId()));
        if (dejaReserve) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cet utilisateur a deja reserve ce livre");
        }

        reservation.setId(null);
        reservation.setReservationDate(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.WAITING);
        reservation.setPosition(file.size() + 1);
        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> afficherAllReservations() {
        List<Reservation> result = new ArrayList<>();
        reservationRepository.findAll().forEach(result::add);
        return result;
    }

    @Override
    public Reservation afficherReservationById(String id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Reservation introuvable : " + id));
    }

    @Override
    public List<Reservation> afficherReservationsByUser(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    @Override
    public void annulerReservation(String id) {
        Reservation reservation = afficherReservationById(id);
        Long bookId = reservation.getBookId();
        reservationRepository.deleteById(id);
        recalculerPositions(bookId);
    }

    /** File d'attente d'un livre : reservations WAITING triees par date. */
    private List<Reservation> fileAttente(Long bookId) {
        return reservationRepository.findByBookId(bookId).stream()
                .filter(r -> r.getStatus() == ReservationStatus.WAITING)
                .sorted(Comparator.comparing(Reservation::getReservationDate))
                .toList();
    }

    /** Apres une annulation, chaque reservation remonte dans la file. */
    private void recalculerPositions(Long bookId) {
        List<Reservation> file = fileAttente(bookId);
        for (int i = 0; i < file.size(); i++) {
            Reservation r = file.get(i);
            r.setPosition(i + 1);
            reservationRepository.save(r);
        }
    }
}
