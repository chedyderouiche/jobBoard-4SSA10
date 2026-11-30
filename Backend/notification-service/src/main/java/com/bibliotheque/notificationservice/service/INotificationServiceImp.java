package com.bibliotheque.notificationservice.service;

import com.bibliotheque.notificationservice.entity.Notification;
import com.bibliotheque.notificationservice.repository.NotificationRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class INotificationServiceImp implements INotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public Notification ajouterNotification(Notification notification) {
        notification.setId(null);
        notification.setSentAt(LocalDateTime.now());
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> afficherAllNotifications() {
        return notificationRepository.findAll();
    }

    @Override
    public Notification afficherNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification introuvable : " + id));
    }

    @Override
    public List<Notification> afficherNotificationsByUser(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public Notification modifierNotification(Long id, Notification notification) {
        Notification existante = afficherNotificationById(id);
        existante.setUserId(notification.getUserId());
        existante.setEmail(notification.getEmail());
        existante.setType(notification.getType());
        existante.setMessage(notification.getMessage());
        return notificationRepository.save(existante);
    }

    @Override
    public void supprimerNotification(Long id) {
        afficherNotificationById(id);
        notificationRepository.deleteById(id);
    }
}