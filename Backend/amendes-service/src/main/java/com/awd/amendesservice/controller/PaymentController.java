package com.awd.amendesservice.controller;

import com.awd.amendesservice.entity.Payment;
import com.awd.amendesservice.enums.PaymentMethod;
import com.awd.amendesservice.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Gestion des Paiements", description = "API pour gérer les paiements")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping
    @Operation(summary = "Lister tous les paiements")
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un paiement par ID")
    public Payment getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id);
    }

    @GetMapping("/fine/{fineId}")
    @Operation(summary = "Lister les paiements d'une amende")
    public List<Payment> getPaymentsByFineId(@PathVariable Long fineId) {
        return paymentService.getPaymentsByFineId(fineId);
    }

    @GetMapping("/method/{method}")
    @Operation(summary = "Lister les paiements par méthode (CREDIT_CARD, CASH, ONLINE_PAYMENT)")
    public List<Payment> getPaymentsByMethod(@PathVariable PaymentMethod method) {
        return paymentService.getPaymentsByMethod(method);
    }

    @PostMapping("/fine/{fineId}")
    @Operation(summary = "Payer une amende depuis l'API Paiements")
    public Payment payFine(@PathVariable Long fineId, @RequestBody Payment payment) {
        return paymentService.payFine(fineId, payment);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un paiement")
    public Payment updatePayment(@PathVariable Long id, @RequestBody Payment payment) {
        return paymentService.updatePayment(id, payment);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un paiement (remet l'amende en UNPAID si plus aucun paiement)")
    public void deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
    }
}