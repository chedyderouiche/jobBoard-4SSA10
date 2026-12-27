package com.bibliotheque.reservationservice.dto;

public record BookDto(String id, String isbn, String title, String author, String category,
                      Integer publicationYear, Integer totalCopies, Integer availableCopies,
                      Boolean available) {}
