package com.awd.amendesservice.service;

import com.awd.amendesservice.entity.Fine;
import com.awd.amendesservice.entity.Payment;
import com.awd.amendesservice.enums.FineStatus;
import com.awd.amendesservice.enums.PaymentMethod;
import com.awd.amendesservice.repository.FineRepository;
import com.awd.amendesservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private FineRepository fineRepository;

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paiement introuvable avec id : " + id));
    }

    public List<Payment> getPaymentsByFineId(Long fineId) {
        return paymentRepository.findByFine_Id(fineId);
    }

    public List<Payment> getPaymentsByMethod(PaymentMethod method) {
        return paymentRepository.findByPaymentMethod(method);
    }

    @Transactional
    public Payment payFine(Long fineId, Payment paymentDetails) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new RuntimeException("Amende introuvable avec id : " + fineId));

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

    @Transactional
    public Payment updatePayment(Long id, Payment details) {
        Payment existing = getPaymentById(id);

        if (details.getAmountPaid() != null) {
            existing.setAmountPaid(details.getAmountPaid());
        }
        if (details.getPaymentMethod() != null) {
            existing.setPaymentMethod(details.getPaymentMethod());
        }
        if (details.getTransactionReference() != null) {
            existing.setTransactionReference(details.getTransactionReference());
        }

        return paymentRepository.save(existing);
    }

    @Transactional
    public void deletePayment(Long id) {
        Payment payment = getPaymentById(id);
        Fine fine = payment.getFine();

        paymentRepository.delete(payment);

        // Si l'amende n'a plus aucun paiement, on la remet en UNPAID
        if (fine != null) {
            List<Payment> remaining = paymentRepository.findByFine_Id(fine.getId());
            if (remaining.isEmpty()) {
                fine.setStatus(FineStatus.UNPAID);
                fineRepository.save(fine);
            }
        }
    }
}