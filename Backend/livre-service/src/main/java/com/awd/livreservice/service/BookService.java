package com.awd.livreservice.service;

import com.awd.livreservice.config.RabbitMQConfig;
import com.awd.livreservice.dto.BookNotificationDTO;
import com.awd.livreservice.entity.Book;
import com.awd.livreservice.entity.Category;
import com.awd.livreservice.repository.BookRepository;
import com.awd.livreservice.repository.CategoryRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookService {

    @Autowired
    private BookRepository repo;

    @Autowired
    private CategoryRepository categoryRepo;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public List<Book> getAll() {
        return repo.findAll();
    }

    // 404 si le livre n'existe pas
    public Book getById(String id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable"));
    }

    // 400 si donnees invalides ou categorie inexistante
    public Book create(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()
                || book.getTotalCopies() == null || book.getTotalCopies() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Titre et totalCopies valides obligatoires");
        }
        resolveCategory(book);
        book.setId(null);
        book.setAvailableCopies(book.getTotalCopies());
        Book saved = repo.save(book);
        rabbitTemplate.convertAndSend(RabbitMQConfig.BOOK_QUEUE,
                new BookNotificationDTO(1L, "bibliotheque@esprit.tn",
                        "Nouveau livre : " + saved.getTitle()));
        return saved;
    }

    // 404 si inexistant, 400 si donnees invalides ou categorie inexistante
    public Book update(String id, Book book) {
        Book existing = getById(id);
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titre obligatoire");
        }
        resolveCategory(book);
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

    // Si categoryId est fourni : on verifie qu'elle existe et on copie son nom dans book.category
    private void resolveCategory(Book book) {
        if (book.getCategoryId() == null || book.getCategoryId().isBlank()) {
            book.setCategoryId(null);
            return;
        }
        Category category = categoryRepo.findById(book.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Categorie inexistante : " + book.getCategoryId()));
        book.setCategory(category.getName());
    }

    // -1 a l'emprunt, +1 au retour ; 409 si le stock ne le permet pas
    public Book changeStock(String id, int delta) {
        Book book = getById(id);
        int stock = (book.getAvailableCopies() == null ? 0 : book.getAvailableCopies()) + delta;
        if (stock < 0 || book.getTotalCopies() == null || stock > book.getTotalCopies()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant ou deja complet");
        }
        book.setAvailableCopies(stock);
        return repo.save(book);
    }
}