package com.bibliotheque.empruntservice.service;

import com.bibliotheque.empruntservice.entity.Loan;

import java.util.List;

public interface ILoanService {

    Loan ajouterEmprunt(Loan loan);
    List<Loan> afficherAllEmprunts();
    Loan afficherEmpruntById(Long id);
    List<Loan> afficherEmpruntsByUser(Long userId);
    Loan retournerEmprunt(Long id);
    Loan prolongerEmprunt(Long id);
}