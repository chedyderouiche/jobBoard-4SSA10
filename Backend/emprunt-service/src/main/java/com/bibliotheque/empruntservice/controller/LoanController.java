package com.bibliotheque.empruntservice.controller;

import com.bibliotheque.empruntservice.entity.Loan;
import com.bibliotheque.empruntservice.service.ILoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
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

    @Operation(summary = "Afficher un emprunt par id")
    @GetMapping("/{id}")
    public Loan afficherEmpruntById(@PathVariable Long id) {
        return loanService.afficherEmpruntById(id);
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
}