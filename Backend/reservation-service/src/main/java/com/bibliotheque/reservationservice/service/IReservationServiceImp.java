package com.bibliotheque.reservationservice.service;

import com.bibliotheque.reservationservice.config.RabbitMQConfig;
import com.bibliotheque.reservationservice.dto.BookDto;
import com.bibliotheque.reservationservice.dto.ReservationNotificationDTO;
import com.bibliotheque.reservationservice.entity.Reservation;
import com.bibliotheque.reservationservice.entity.ReservationStatus;
import com.bibliotheque.reservationservice.entity.WaitingList;
import com.bibliotheque.reservationservice.feignClient.LivreClient;
import com.bibliotheque.reservationservice.repository.ReservationRepository;
import lombok.AllArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@AllArgsConstructor
public class IReservationServiceImp implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final IWaitingListService waitingListService;
    private final LivreClient livreClient;
    private final RabbitTemplate rabbitTemplate;

    // synchronized : deux demandes simultanees ne doivent pas obtenir la meme position
    @Override
    public synchronized Reservation ajouterReservation(Reservation reservation) {
        // Regle 1 : le livre doit exister (sinon FeignException.NotFound -> 404)
        BookDto book = livreClient.findById(reservation.getBookId());

        // Regle 2 : on ne reserve qu'un livre indisponible
        if (Boolean.TRUE.equals(book.available())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce livre est disponible : empruntez-le directement");
        }

        WaitingList file = waitingListService.obtenirOuCreerFile(book);

        // Regle 3 : une seule reservation active par utilisateur et par livre
        boolean dejaReserve = afficherReservationsByUser(reservation.getUserId()).stream()
                .anyMatch(r -> book.id().equals(r.getBookId()));
        if (dejaReserve) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cet utilisateur a deja reserve ce livre");
        }

        // Regle 4 : la file ne doit pas etre pleine
        int enAttente = fileAttente(file.getId()).size();
        if (enAttente >= file.getMaxSize()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La file d'attente de ce livre est pleine");
        }

        reservation.setId(null);
        reservation.setWaitingListId(file.getId());
        reservation.setReservationDate(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.WAITING);
        reservation.setPosition(enAttente + 1);
        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> afficherAllReservations() {
        List<Reservation> result = new ArrayList<>();
        reservationRepository.findAll().forEach(result::add);
        return result;
    }

    @Override
    public Reservation afficherReservationById(String id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Reservation introuvable : " + id));
    }

    /** Reservations actives (WAITING ou NOTIFIED) d'un utilisateur, la plus ancienne d'abord. */
    @Override
    public List<Reservation> afficherReservationsByUser(Long userId) {
        return reservationRepository.findByUserId(userId).stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                .sorted(Comparator.comparing(Reservation::getReservationDate))
                .toList();
    }

    @Override
    public List<Reservation> afficherReservationsByFile(String waitingListId) {
        waitingListService.afficherFileById(waitingListId);   // 404 si la file n'existe pas
        return reservationRepository.findByWaitingListId(waitingListId).stream()
                .sorted(Comparator.comparing(Reservation::getReservationDate))
                .toList();
    }

    /**
     * Attribue un exemplaire revenu au premier de la file (WAITING -> NOTIFIED).
     * L'utilisateur est prevenu par Notifications (RabbitMQ, BOOK_AVAILABLE_FOR_RESERVATION).
     */
    @Override
    public synchronized Reservation attribuerAuSuivant(String waitingListId) {
        WaitingList file = waitingListService.afficherFileById(waitingListId);
        List<Reservation> enAttente = fileAttente(waitingListId);
        if (enAttente.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Aucune reservation en attente");
        }

        // Chaque exemplaire disponible ne peut etre promis qu'a une seule personne
        BookDto book = livreClient.findById(file.getBookId());
        int disponibles = book.availableCopies() == null ? 0 : book.availableCopies();
        long dejaPromis = reservationRepository.findByWaitingListId(waitingListId).stream()
                .filter(r -> r.getStatus() == ReservationStatus.NOTIFIED)
                .count();
        if (dejaPromis >= disponibles) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Aucun exemplaire libre a attribuer");
        }

        Reservation premiere = enAttente.get(0);
        premiere.setStatus(ReservationStatus.NOTIFIED);
        premiere.setPosition(null);
        Reservation saved = reservationRepository.save(premiere);
        recalculerPositions(waitingListId);
        envoyerNotification(saved, file);
        return saved;
    }

    @Override
    public synchronized void annulerReservation(String id) {
        Reservation reservation = afficherReservationById(id);
        reservationRepository.deleteById(id);
        if (reservation.getWaitingListId() != null) {
            recalculerPositions(reservation.getWaitingListId());
        }
    }

    /** Si RabbitMQ est arrete, l'attribution reste valable : seule la notification est perdue. */
    private void envoyerNotification(Reservation reservation, WaitingList file) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.RESERVATION_QUEUE,
                    new ReservationNotificationDTO(reservation.getUserId(), "bibliotheque@esprit.tn",
                            "Le livre \"" + file.getBookTitle() + "\" est disponible pour vous"));
        } catch (AmqpException e) {
            System.err.println("Notification non envoyee a RabbitMQ : " + e.getMessage());
        }
    }

    /** Reservations WAITING d'une file, triees par date. */
    private List<Reservation> fileAttente(String waitingListId) {
        return reservationRepository.findByWaitingListId(waitingListId).stream()
                .filter(r -> r.getStatus() == ReservationStatus.WAITING)
                .sorted(Comparator.comparing(Reservation::getReservationDate))
                .toList();
    }

    /** Apres une annulation ou une attribution, chaque reservation remonte dans la file. */
    private void recalculerPositions(String waitingListId) {
        List<Reservation> file = fileAttente(waitingListId);
        for (int i = 0; i < file.size(); i++) {
            Reservation r = file.get(i);
            r.setPosition(i + 1);
            reservationRepository.save(r);
        }
    }
}
