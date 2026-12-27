package com.bibliotheque.reservationservice.controller;

import com.bibliotheque.reservationservice.entity.Reservation;
import com.bibliotheque.reservationservice.entity.WaitingList;
import com.bibliotheque.reservationservice.service.IReservationService;
import com.bibliotheque.reservationservice.service.IWaitingListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Sous /api/reservations pour passer par la route existante de la Gateway
@RestController
@AllArgsConstructor
@RequestMapping("/api/reservations/waiting-lists")
@Tag(name = "Files d'attente", description = "Une file d'attente par livre")
public class WaitingListController {

    private final IWaitingListService waitingListService;
    private final IReservationService reservationService;

    @Operation(summary = "Creer la file d'attente d'un livre (201 / 400 / 404 / 409)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WaitingList ajouterFile(@Valid @RequestBody WaitingList waitingList) {
        return waitingListService.ajouterFile(waitingList);
    }

    @Operation(summary = "Afficher toutes les files d'attente")
    @GetMapping
    public List<WaitingList> afficherAllFiles() {
        return waitingListService.afficherAllFiles();
    }

    @Operation(summary = "Afficher une file d'attente par id (200 / 404)")
    @GetMapping("/{id}")
    public WaitingList afficherFileById(@PathVariable String id) {
        return waitingListService.afficherFileById(id);
    }

    @Operation(summary = "Afficher les reservations d'une file (200 / 404)")
    @GetMapping("/{id}/reservations")
    public List<Reservation> afficherReservations(@PathVariable String id) {
        return reservationService.afficherReservationsByFile(id);
    }

    @Operation(summary = "Modifier la taille maximale d'une file (200 / 400 / 404 / 409)")
    @PutMapping("/{id}")
    public WaitingList modifierFile(@PathVariable String id, @Valid @RequestBody WaitingList waitingList) {
        return waitingListService.modifierFile(id, waitingList);
    }

    @Operation(summary = "Attribuer le livre au premier de la file (200 / 404 / 409)")
    @PutMapping("/{id}/next")
    public Reservation attribuerAuSuivant(@PathVariable String id) {
        return reservationService.attribuerAuSuivant(id);
    }

    @Operation(summary = "Supprimer une file vide (204 / 404 / 409)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerFile(@PathVariable String id) {
        waitingListService.supprimerFile(id);
    }
}
