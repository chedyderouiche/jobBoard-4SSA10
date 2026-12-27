package com.bibliotheque.reservationservice.controller;

import com.bibliotheque.reservationservice.entity.Reservation;
import com.bibliotheque.reservationservice.service.IReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "File d'attente des livres indisponibles")
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(summary = "Reserver un livre indisponible (201 / 400 / 404 / 409)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation ajouterReservation(@Valid @RequestBody Reservation reservation) {
        return reservationService.ajouterReservation(reservation);
    }

    @Operation(summary = "Afficher toutes les reservations")
    @GetMapping
    public List<Reservation> afficherAllReservations() {
        return reservationService.afficherAllReservations();
    }

    @Operation(summary = "Afficher une reservation par id")
    @GetMapping("/{id}")
    public Reservation afficherReservationById(@PathVariable String id) {
        return reservationService.afficherReservationById(id);
    }

    @Operation(summary = "Afficher les reservations actives d'un utilisateur")
    @GetMapping("/user/{userId}")
    public List<Reservation> afficherReservationsByUser(@PathVariable Long userId) {
        return reservationService.afficherReservationsByUser(userId);
    }

    @Operation(summary = "Annuler une reservation")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void annulerReservation(@PathVariable String id) {
        reservationService.annulerReservation(id);
    }
}
