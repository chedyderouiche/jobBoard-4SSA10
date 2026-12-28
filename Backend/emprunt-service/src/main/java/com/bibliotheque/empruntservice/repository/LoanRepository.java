package com.bibliotheque.empruntservice.repository;

import com.bibliotheque.empruntservice.entity.Loan;
import com.bibliotheque.empruntservice.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {


    List<Loan> findByUserId(Long userId);
    boolean existsByUserIdAndBookIdAndStatus(Long userId, String bookId, LoanStatus status);
}