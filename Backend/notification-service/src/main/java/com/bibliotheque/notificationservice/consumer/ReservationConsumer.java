package com.bibliotheque.notificationservice.consumer;

import com.bibliotheque.notificationservice.config.RabbitMQConfig;
import com.bibliotheque.notificationservice.dto.UserNotificationDTO;
import com.bibliotheque.notificationservice.entity.EventType;
import com.bibliotheque.notificationservice.entity.Notification;
import com.bibliotheque.notificationservice.service.INotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class ReservationConsumer {

    private final INotificationService notificationService;

    public ReservationConsumer(INotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.RESERVATION_QUEUE)
    public void recevoir(UserNotificationDTO dto) {
        Notification notification = new Notification();
        notification.setUserId(dto.userId());
        notification.setEmail(dto.email());
        notification.setType(EventType.BOOK_AVAILABLE_FOR_RESERVATION);
        notification.setMessage(dto.message());
        notificationService.ajouterNotification(notification);
    }
}