package com.bibliotheque.empruntservice.service;

import com.bibliotheque.empruntservice.entity.Loan;
import com.bibliotheque.empruntservice.entity.LoanStatus;
import com.bibliotheque.empruntservice.repository.LoanRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class ILoanServiceImp implements ILoanService {

    private final LoanRepository loanRepository;

    @Override
    public Loan ajouterEmprunt(Loan loan) {
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        loan.setReturnDate(null);
        loan.setStatus(LoanStatus.ACTIVE);
        return loanRepository.save(loan);
    }

    @Override
    public List<Loan> afficherAllEmprunts() {
        return loanRepository.findAll();
    }

    @Override
    public Loan afficherEmpruntById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Emprunt introuvable : " + id));
    }

    @Override
    public List<Loan> afficherEmpruntsByUser(Long userId) {
        return loanRepository.findByUserId(userId);
    }

    @Override
    public Loan retournerEmprunt(Long id) {
        Loan loan = afficherEmpruntById(id);
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Emprunt deja retourne");
        }
        loan.setReturnDate(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);
        return loanRepository.save(loan);
    }

    @Override
    public Loan prolongerEmprunt(Long id) {
        Loan loan = afficherEmpruntById(id);
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seul un emprunt actif peut etre prolonge");
        }
        loan.setDueDate(loan.getDueDate().plusDays(7));
        return loanRepository.save(loan);
    }
}