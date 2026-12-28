package com.awd.amendesservice.controller;

import com.awd.amendesservice.entity.Fine;
import com.awd.amendesservice.entity.Payment;
import com.awd.amendesservice.service.FineService;
import com.awd.amendesservice.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fines")
@Tag(name = "Gestion des Amendes", description = "API pour gérer les amendes et leurs paiements")
public class FineController {

    @Autowired
    private FineService fineService;

    @Autowired
    private PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Créer une nouvelle amende")
    public Fine createFine(@RequestBody Fine fine) {
        return fineService.createFine(fine);
    }

    @GetMapping
    @Operation(summary = "Lister toutes les amendes")
    public List<Fine> getAllFines() {
        return fineService.getAllFines();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Lister les amendes d'un utilisateur")
    public List<Fine> getFinesByUserId(@PathVariable Long userId) {
        return fineService.getFinesByUserId(userId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une amende par ID")
    public Fine getFineById(@PathVariable Long id) {
        return fineService.getFineById(id);
    }

    // 5. PUT /api/fines/{id}/pay
    @PutMapping("/{id}/pay")
    @Operation(summary = "Payer une amende")
    public Payment payFine(@PathVariable Long id, @RequestBody Payment payment) {
        return paymentService.payFine(id, payment);
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Annuler une amende")
    public Fine cancelFine(@PathVariable Long id) {
        return fineService.cancelFine(id);
    }

    @PutMapping("/{id}/late-fee/{daysOverdue}")
    @Operation(summary = "Appliquer une pénalité de retard à une amende")
    public Fine applyLateFee(@PathVariable Long id, @PathVariable int daysOverdue) {
        return fineService.applyLateFee(id, daysOverdue);
    }
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une amende (et ses paiements)")
    public void deleteFine(@PathVariable Long id) {
        fineService.deleteFine(id);
    }
}