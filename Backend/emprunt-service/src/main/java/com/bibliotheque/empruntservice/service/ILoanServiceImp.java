package com.bibliotheque.empruntservice.service;

import com.bibliotheque.empruntservice.dto.BookDto;
import com.bibliotheque.empruntservice.dto.LoanResponse;
import com.bibliotheque.empruntservice.dto.UserDto;
import com.bibliotheque.empruntservice.entity.Loan;
import com.bibliotheque.empruntservice.entity.LoanExtension;
import com.bibliotheque.empruntservice.entity.LoanStatus;
import com.bibliotheque.empruntservice.feignClient.LivreClient;
import com.bibliotheque.empruntservice.feignClient.UtilisateurClient;
import com.bibliotheque.empruntservice.producer.LoanProducer;
import com.bibliotheque.empruntservice.repository.LoanExtensionRepository;
import com.bibliotheque.empruntservice.repository.LoanRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.bibliotheque.empruntservice.dto.LoanNotificationDTO;
import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
public class ILoanServiceImp implements ILoanService {

    private final LoanRepository loanRepository;
    private final LoanExtensionRepository loanExtensionRepository;
    private final UtilisateurClient utilisateurClient;
    private final LivreClient livreClient;
    private final LoanProducer loanProducer;

    @Override
    public Loan ajouterEmprunt(Loan loan) {
        // Regle 1 : l'utilisateur doit exister (sinon FeignException.NotFound -> 404)
        UserDto user = utilisateurClient.findById(loan.getUserId());

        // Regle 2 : le livre doit exister (sinon 404)
        BookDto book = livreClient.findById(loan.getBookId());

        // Regle 3 : le livre doit etre disponible
        if (book.available() == null || !book.available()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce livre n'est pas disponible");
        }

        // Regle 4 : pas deux emprunts ACTIVE du meme livre par le meme utilisateur
        if (loanRepository.existsByUserIdAndBookIdAndStatus(loan.getUserId(), loan.getBookId(), LoanStatus.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet utilisateur a deja emprunte ce livre");
        }

        livreClient.borrow(loan.getBookId());
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));
        loan.setReturnDate(null);
        loan.setStatus(LoanStatus.ACTIVE);
        Loan saved = loanRepository.save(loan);

        String message = "Votre emprunt du livre \"" + book.title() + "\" est enregistre. Retour avant le " + saved.getDueDate();
        loanProducer.envoyerNotification(new LoanNotificationDTO(user.id(), user.email(), message));

        return saved;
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
        livreClient.giveBack(loan.getBookId());
        loan.setReturnDate(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);
        return loanRepository.save(loan);
    }

    @Override
    public Loan prolongerEmprunt(Long id) {
        Loan loan = afficherEmpruntById(id);

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Seul un emprunt ACTIVE peut etre prolonge");
        }

        LoanExtension extension = new LoanExtension();
        extension.setExtensionDate(LocalDate.now());
        extension.setOldDueDate(loan.getDueDate());

        loan.setDueDate(loan.getDueDate().plusDays(7));

        extension.setNewDueDate(loan.getDueDate());
        extension.setLoan(loan);
        loanExtensionRepository.save(extension);

        return loanRepository.save(loan);
    }

    @Override
    public List<LoanExtension> afficherProlongations(Long loanId) {
        afficherEmpruntById(loanId);   // 404 si l'emprunt n'existe pas
        return loanExtensionRepository.findByLoanId(loanId);
    }

    @Override
    public LoanResponse afficherEmpruntDetails(Long id) {
        Loan loan = afficherEmpruntById(id);
        UserDto user = utilisateurClient.findById(loan.getUserId());
        BookDto book = livreClient.findById(loan.getBookId());
        return new LoanResponse(loan.getId(), loan.getLoanDate(), loan.getDueDate(),
                loan.getReturnDate(), loan.getStatus(), user, book);
    }

    @Override
    public void supprimerEmprunt(Long id) {
        Loan loan = afficherEmpruntById(id);   // 404 si l'emprunt n'existe pas
        // un livre encore chez l'etudiant : il faut d'abord le retourner (sinon le stock serait faux)
        if (loan.getStatus() == LoanStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Emprunt actif : retournez le livre avant de le supprimer");
        }
        // supprimer d'abord les prolongations (cle etrangere loan_id), puis l'emprunt
        loanExtensionRepository.deleteAll(loanExtensionRepository.findByLoanId(id));
        loanRepository.delete(loan);
    }

}