package com.awd.amendesservice.repository;

import com.awd.amendesservice.entity.Payment;
import com.awd.amendesservice.enums.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByFine_Id(Long fineId);
    List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);
}