package com.bibliotheque.notificationservice.controller;

import com.bibliotheque.notificationservice.entity.Notification;
import com.bibliotheque.notificationservice.service.INotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Gestion des notifications")
public class NotificationController {

    private final INotificationService notificationService;

    @Operation(summary = "Creer une notification")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notification ajouterNotification(@Valid @RequestBody Notification notification) {
        return notificationService.ajouterNotification(notification);
    }

    @Operation(summary = "Afficher toutes les notifications")
    @GetMapping
    public List<Notification> afficherAllNotifications() {
        return notificationService.afficherAllNotifications();
    }

    @Operation(summary = "Afficher une notification par id")
    @GetMapping("/{id}")
    public Notification afficherNotificationById(@PathVariable Long id) {
        return notificationService.afficherNotificationById(id);
    }

    @Operation(summary = "Afficher les notifications d'un utilisateur")
    @GetMapping("/user/{userId}")
    public List<Notification> afficherNotificationsByUser(@PathVariable Long userId) {
        return notificationService.afficherNotificationsByUser(userId);
    }

    @Operation(summary = "Modifier une notification")
    @PutMapping("/{id}")
    public Notification modifierNotification(@PathVariable Long id, @Valid @RequestBody Notification notification) {
        return notificationService.modifierNotification(id, notification);
    }

    @Operation(summary = "Supprimer une notification")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerNotification(@PathVariable Long id) {
        notificationService.supprimerNotification(id);
    }
}