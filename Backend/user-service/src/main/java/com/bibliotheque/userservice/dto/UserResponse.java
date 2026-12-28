package com.bibliotheque.userservice.dto;

import com.bibliotheque.userservice.entity.Role;
import com.bibliotheque.userservice.entity.User;
import java.time.LocalDateTime;

public record UserResponse(Long id, String firstName, String lastName, String email,
                           Role role, LocalDateTime createdAt) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFirstName(), u.getLastName(),
                u.getEmail(), u.getRole(), u.getCreatedAt());
    }
}