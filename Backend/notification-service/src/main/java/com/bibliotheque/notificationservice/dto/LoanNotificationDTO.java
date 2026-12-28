package com.bibliotheque.notificationservice.dto;

public record LoanNotificationDTO(Long userId, String email, String message) {}
