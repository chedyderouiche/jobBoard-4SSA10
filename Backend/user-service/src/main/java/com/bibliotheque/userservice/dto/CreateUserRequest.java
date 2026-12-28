package com.bibliotheque.userservice.dto;

import com.bibliotheque.userservice.entity.Role;
import jakarta.validation.constraints.*;

public record CreateUserRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, message = "le mot de passe doit contenir au moins 6 caractères") String password,
        Role role
) {}