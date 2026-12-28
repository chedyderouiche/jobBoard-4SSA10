package com.bibliotheque.empruntservice.feignClient;

import com.bibliotheque.empruntservice.dto.BookDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "livre-service")
public interface LivreClient {
    @GetMapping("/api/books/{id}")
    BookDto findById(@PathVariable("id") String id);

    @PutMapping("/api/books/{id}/borrow")
    void borrow(@PathVariable("id") String id);

    @PutMapping("/api/books/{id}/return")
    void giveBack(@PathVariable("id") String id);
}