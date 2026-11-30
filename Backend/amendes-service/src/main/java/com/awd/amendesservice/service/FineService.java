package com.awd.amendesservice.service;

import com.awd.amendesservice.entity.Fine;
import com.awd.amendesservice.entity.Payment;
import com.awd.amendesservice.enums.FineStatus;
import com.awd.amendesservice.repository.FineRepository;
import com.awd.amendesservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FineService {

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // Créer une nouvelle amende
    public Fine createFine(Fine fine) {
        fine.setCreatedAt(LocalDateTime.now());
        fine.setStatus(FineStatus.UNPAID);
        return fineRepository.save(fine);
    }

    // Récupérer toutes les amendes d'un utilisateur
    public List<Fine> getFinesByUserId(Long userId) {
        return fineRepository.findByUserId(userId);
    }

    // Récupérer une amende par son ID
    public Fine getFineById(Long id) {
        return fineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Amende introuvable"));
    }

    // Payer une amende
    public Payment payFine(Long fineId, Payment paymentDetails) {
        Fine fine = getFineById(fineId);

        // On complète les infos du paiement
        paymentDetails.setFine(fine);
        paymentDetails.setPaymentDate(LocalDateTime.now());

        // On change le statut de l'amende
        fine.setStatus(FineStatus.PAID);
        fineRepository.save(fine);

        // On sauvegarde le paiement
        return paymentRepository.save(paymentDetails);
    }
}