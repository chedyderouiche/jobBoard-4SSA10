package com.awd.livreservice.controller;

import com.awd.livreservice.entity.Book;
import com.awd.livreservice.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService service;

    // GET /api/books -> 200
    @GetMapping
    public List<Book> getAll() {
        return service.getAll();
    }

    // GET /api/books/{id} -> 200, 404
    @GetMapping("/{id}")
    public Book getById(@PathVariable String id) {
        return service.getById(id);
    }

    // POST /api/books -> 201, 400
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@RequestBody Book book) {
        return service.create(book);
    }

    // PUT /api/books/{id} -> 200, 400, 404
    @PutMapping("/{id}")
    public Book update(@PathVariable String id, @RequestBody Book book) {
        return service.update(id, book);
    }

    // DELETE /api/books/{id} -> 204, 404, 409
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }

    // PUT /api/books/{id}/borrow -> 200, 404, 409
    @PutMapping("/{id}/borrow")
    public Book borrow(@PathVariable String id) {
        return service.changeStock(id, -1);
    }

    // PUT /api/books/{id}/return -> 200, 404, 409
    @PutMapping("/{id}/return")
    public Book giveBack(@PathVariable String id) {
        return service.changeStock(id, 1);
    }
}
