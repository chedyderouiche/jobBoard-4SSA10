package com.bibliotheque.reservationservice.dto;

public record ReservationNotificationDTO(Long userId, String email, String message) {}
