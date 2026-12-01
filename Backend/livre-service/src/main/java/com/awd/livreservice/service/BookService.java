package com.awd.livreservice.service;

import com.awd.livreservice.entity.Book;
import com.awd.livreservice.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookService {

    @Autowired
    private BookRepository repo;

    public List<Book> getAll() {
        return repo.findAll();
    }

    // 404 si le livre n'existe pas
    public Book getById(String id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable"));
    }

    // 400 si donnees invalides
    public Book create(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()
                || book.getTotalCopies() == null || book.getTotalCopies() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Titre et totalCopies valides obligatoires");
        }
        book.setId(null);
        book.setAvailableCopies(book.getTotalCopies());
        return repo.save(book);
    }

    // 404 si inexistant, 400 si donnees invalides
    public Book update(String id, Book book) {
        Book existing = getById(id);
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titre obligatoire");
        }
        book.setId(id);
        // on conserve le stock disponible calcule par les evenements
        book.setAvailableCopies(existing.getAvailableCopies());
        if (book.getTotalCopies() == null) {
            book.setTotalCopies(existing.getTotalCopies());
        }
        return repo.save(book);
    }

    // 404 si inexistant, 409 si des exemplaires sont encore empruntes
    public void delete(String id) {
        Book book = getById(id);
        if (book.getAvailableCopies() != null && book.getTotalCopies() != null
                && book.getAvailableCopies() < book.getTotalCopies()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Livre actuellement emprunte");
        }
        repo.deleteById(id);
    }
}
