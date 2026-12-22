package com.awd.amendesservice.service;

import com.awd.amendesservice.entity.Fine;
import com.awd.amendesservice.entity.Payment;
import com.awd.amendesservice.enums.FineStatus;
import com.awd.amendesservice.repository.FineRepository;
import com.awd.amendesservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FineService {

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    public Fine createFine(Fine fine) {
        fine.setCreatedAt(LocalDateTime.now());
        if (fine.getStatus() == null) {
            fine.setStatus(FineStatus.UNPAID);
        }
        return fineRepository.save(fine);
    }

    public List<Fine> getAllFines() {
        return fineRepository.findAll();
    }

    public List<Fine> getFinesByUserId(Long userId) {
        return fineRepository.findByUserId(userId);
    }

    public Fine getFineById(Long id) {
        return fineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Amende introuvable avec id : " + id));
    }

    @Transactional
    public Payment payFine(Long fineId, Payment paymentDetails) {
        Fine fine = getFineById(fineId);

        if (fine.getStatus() == FineStatus.PAID) {
            throw new RuntimeException("Cette amende est déjà payée !");
        }

        paymentDetails.setFine(fine);
        paymentDetails.setPaymentDate(LocalDateTime.now());

        if (paymentDetails.getAmountPaid() == null) {
            paymentDetails.setAmountPaid(fine.getAmount());
        }

        fine.setStatus(FineStatus.PAID);
        fineRepository.save(fine);

        return paymentRepository.save(paymentDetails);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPaymentsByFineId(Long fineId) {
        return paymentRepository.findByFine_Id(fineId);
    }
}