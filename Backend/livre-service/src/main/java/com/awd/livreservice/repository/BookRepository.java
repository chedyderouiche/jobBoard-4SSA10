package com.awd.livreservice.repository;

import com.awd.livreservice.entity.Book;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BookRepository extends MongoRepository<Book, String> {

    boolean existsByCategoryId(String categoryId);

    List<Book> findByCategoryId(String categoryId);
}
