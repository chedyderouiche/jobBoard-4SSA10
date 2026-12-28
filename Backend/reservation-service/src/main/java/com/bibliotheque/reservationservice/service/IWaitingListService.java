package com.bibliotheque.reservationservice.service;

import com.bibliotheque.reservationservice.dto.BookDto;
import com.bibliotheque.reservationservice.entity.WaitingList;

import java.util.List;

public interface IWaitingListService {

    WaitingList ajouterFile(WaitingList waitingList);
    WaitingList obtenirOuCreerFile(BookDto book);
    List<WaitingList> afficherAllFiles();
    WaitingList afficherFileById(String id);
    WaitingList modifierFile(String id, WaitingList waitingList);
    void supprimerFile(String id);
}
