package com.bibliotheque.reservationservice.repository;

import com.bibliotheque.reservationservice.entity.WaitingList;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface WaitingListRepository extends CrudRepository<WaitingList, String> {

    List<WaitingList> findByBookId(String bookId);
}
