package com.bibliotheque.notificationservice.consumer;

import com.bibliotheque.notificationservice.dto.UserNotificationDTO;
import com.bibliotheque.notificationservice.entity.EventType;
import com.bibliotheque.notificationservice.entity.Notification;
import com.bibliotheque.notificationservice.service.INotificationService;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
public class BookConsumer {

    private final INotificationService notificationService;

    public BookConsumer(INotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Bean
    public Queue bookQueue() {
        return new Queue("bookQueue", true);
    }

    @RabbitListener(queues = "bookQueue")
    public void recevoir(UserNotificationDTO dto) {
        Notification notification = new Notification();
        notification.setUserId(dto.userId());
        notification.setEmail(dto.email());
        notification.setType(EventType.BOOK_ADDED);
        notification.setMessage(dto.message());
        notificationService.ajouterNotification(notification);
    }
}