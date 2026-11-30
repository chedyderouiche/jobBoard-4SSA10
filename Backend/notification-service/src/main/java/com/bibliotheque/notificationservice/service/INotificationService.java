package com.bibliotheque.notificationservice.service;

import com.bibliotheque.notificationservice.entity.Notification;

import java.util.List;

public interface INotificationService {

    Notification ajouterNotification(Notification notification);
    List<Notification> afficherAllNotifications();
    Notification afficherNotificationById(Long id);
    List<Notification> afficherNotificationsByUser(Long userId);
    Notification modifierNotification(Long id, Notification notification);
    void supprimerNotification(Long id);
}