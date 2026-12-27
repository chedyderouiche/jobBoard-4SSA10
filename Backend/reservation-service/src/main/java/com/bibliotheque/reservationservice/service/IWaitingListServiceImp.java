package com.bibliotheque.reservationservice.service;

import com.bibliotheque.reservationservice.dto.BookDto;
import com.bibliotheque.reservationservice.entity.ReservationStatus;
import com.bibliotheque.reservationservice.entity.WaitingList;
import com.bibliotheque.reservationservice.feignClient.LivreClient;
import com.bibliotheque.reservationservice.repository.ReservationRepository;
import com.bibliotheque.reservationservice.repository.WaitingListRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class IWaitingListServiceImp implements IWaitingListService {

    private static final int TAILLE_PAR_DEFAUT = 10;

    private final WaitingListRepository waitingListRepository;
    private final ReservationRepository reservationRepository;
    private final LivreClient livreClient;

    @Override
    public synchronized WaitingList ajouterFile(WaitingList waitingList) {
        // Le livre doit exister (sinon FeignException.NotFound -> 404)
        BookDto book = livreClient.findById(waitingList.getBookId());

        if (!waitingListRepository.findByBookId(book.id()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce livre a deja une file d'attente");
        }
        return creer(book, waitingList.getMaxSize());
    }

    @Override
    public synchronized WaitingList obtenirOuCreerFile(BookDto book) {
        List<WaitingList> files = waitingListRepository.findByBookId(book.id());
        return files.isEmpty() ? creer(book, null) : files.get(0);
    }

    @Override
    public List<WaitingList> afficherAllFiles() {
        List<WaitingList> result = new ArrayList<>();
        waitingListRepository.findAll().forEach(result::add);
        return result;
    }

    @Override
    public WaitingList afficherFileById(String id) {
        return waitingListRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "File d'attente introuvable : " + id));
    }

    /** Seule la taille maximale est modifiable : le livre d'une file ne change pas. */
    @Override
    public WaitingList modifierFile(String id, WaitingList waitingList) {
        WaitingList existante = afficherFileById(id);
        if (waitingList.getMaxSize() != null) {
            long enAttente = reservationRepository.findByWaitingListId(id).stream()
                    .filter(r -> r.getStatus() == ReservationStatus.WAITING)
                    .count();
            if (waitingList.getMaxSize() < enAttente) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Deja " + enAttente + " reservations en attente dans cette file");
            }
            existante.setMaxSize(waitingList.getMaxSize());
        }
        return waitingListRepository.save(existante);
    }

    @Override
    public void supprimerFile(String id) {
        afficherFileById(id);
        if (!reservationRepository.findByWaitingListId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer : la file contient des reservations");
        }
        waitingListRepository.deleteById(id);
    }

    private WaitingList creer(BookDto book, Integer maxSize) {
        WaitingList file = new WaitingList();
        file.setBookId(book.id());
        file.setBookTitle(book.title());
        file.setMaxSize(maxSize == null ? TAILLE_PAR_DEFAUT : maxSize);
        file.setCreatedAt(LocalDateTime.now());
        return waitingListRepository.save(file);
    }
}
