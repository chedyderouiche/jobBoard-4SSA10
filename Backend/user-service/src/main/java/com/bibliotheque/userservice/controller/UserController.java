package com.bibliotheque.userservice.controller;

import com.bibliotheque.userservice.dto.*;
import com.bibliotheque.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs", description = "Comptes, authentification et rôles")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Connexion (200 / 401)")
    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest req) { return userService.login(req); }

    @Operation(summary = "Créer un utilisateur (201 / 400 / 409)")
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(req));
    }

    @Operation(summary = "Lister les utilisateurs (200)")
    @GetMapping
    public List<UserResponse> getAll() { return userService.getAll(); }

    @Operation(summary = "Obtenir un utilisateur (200 / 404)")
    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) { return userService.getById(id); }

    @Operation(summary = "Modifier un utilisateur (200 / 400 / 404 / 409)")
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
        return userService.update(id, req);
    }

    @Operation(summary = "Supprimer un utilisateur (204 / 404)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { userService.delete(id); }
}