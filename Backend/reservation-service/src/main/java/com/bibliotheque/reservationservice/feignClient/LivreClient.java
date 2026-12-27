package com.bibliotheque.reservationservice.feignClient;

import com.bibliotheque.reservationservice.dto.BookDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "livre-service")
public interface LivreClient {

    @GetMapping("/api/books/{id}")
    BookDto findById(@PathVariable("id") String id);
}
