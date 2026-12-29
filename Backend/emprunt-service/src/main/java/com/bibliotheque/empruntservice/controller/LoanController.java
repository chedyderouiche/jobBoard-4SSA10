package com.bibliotheque.empruntservice.controller;

import com.bibliotheque.empruntservice.dto.LoanResponse;
import com.bibliotheque.empruntservice.entity.Loan;
import com.bibliotheque.empruntservice.entity.LoanExtension;
import com.bibliotheque.empruntservice.service.ILoanService;
import feign.FeignException;
import feign.codec.DecodeException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/loans")
@Tag(name = "Emprunts", description = "Gestion des emprunts")
public class LoanController {

    private final ILoanService loanService;

    @Operation(summary = "Creer un emprunt")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Loan ajouterEmprunt(@Valid @RequestBody Loan loan) {
        return loanService.ajouterEmprunt(loan);
    }

    @Operation(summary = "Afficher tous les emprunts")
    @GetMapping
    public List<Loan> afficherAllEmprunts() {
        return loanService.afficherAllEmprunts();
    }

    @Operation(summary = "Afficher un emprunt avec l'utilisateur et le livre")
    @GetMapping("/{id}")
    public LoanResponse afficherEmpruntById(@PathVariable Long id) {
        return loanService.afficherEmpruntDetails(id);
    }

    @Operation(summary = "Afficher les emprunts d'un utilisateur")
    @GetMapping("/user/{userId}")
    public List<Loan> afficherEmpruntsByUser(@PathVariable Long userId) {
        return loanService.afficherEmpruntsByUser(userId);
    }

    @Operation(summary = "Retourner un livre")
    @PutMapping("/{id}/return")
    public Loan retournerEmprunt(@PathVariable Long id) {
        return loanService.retournerEmprunt(id);
    }

    @Operation(summary = "Prolonger un emprunt")
    @PutMapping("/{id}/extend")
    public Loan prolongerEmprunt(@PathVariable Long id) {
        return loanService.prolongerEmprunt(id);
    }

    @GetMapping("/{id}/extensions")
    public List<LoanExtension> afficherProlongations(@PathVariable Long id) {
        return loanService.afficherProlongations(id);
    }

    @Operation(summary = "Supprimer un emprunt retourne (et ses prolongations)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEmprunt(@PathVariable Long id) {
        loanService.supprimerEmprunt(id);
    }

    // Utilisateur ou livre introuvable -> 404
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> remoteNotFound(FeignException.NotFound e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Utilisateur ou livre introuvable : " + e.getMessage());
    }

    // JSON du service distant illisible pour le DTO -> 502
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> remoteUnreadable(DecodeException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Reponse illisible : " + e.getMessage());
    }

    // Utilisateurs ou Livres arrete / absent d'Eureka -> 503
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> remoteUnavailable(FeignException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Service UTILISATEUR ou LIVRE indisponible : " + e.getMessage());
    }

    // Livres refuse (plus d'exemplaire) -> 409
    @ExceptionHandler(FeignException.Conflict.class)
    public ResponseEntity<String> remoteConflict(FeignException.Conflict e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Livre indisponible : plus d'exemplaire en stock");
    }
}