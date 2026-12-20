package com.bibliotheque.empruntservice.repository;

import com.bibliotheque.empruntservice.entity.LoanExtension;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanExtensionRepository extends JpaRepository<LoanExtension, Long> {
    List<LoanExtension> findByLoanId(Long loanId);
}
