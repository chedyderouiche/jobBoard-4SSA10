package com.bibliotheque.empruntservice.dto;

import com.bibliotheque.empruntservice.entity.LoanStatus;
import java.time.LocalDate;

public record LoanResponse(Long id, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate,
                           LoanStatus status, UserDto user, BookDto book) {}
