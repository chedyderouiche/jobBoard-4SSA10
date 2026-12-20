package com.bibliotheque.empruntservice.dto;

public record LoanNotificationDTO(Long userId, String email, String message) {}
