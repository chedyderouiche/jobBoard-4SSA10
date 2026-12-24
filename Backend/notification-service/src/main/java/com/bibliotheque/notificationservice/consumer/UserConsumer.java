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
public class UserConsumer {

    private final INotificationService notificationService;

    public UserConsumer(INotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Bean
    public Queue userQueue() {
        return new Queue("userQueue", true);
    }

    @RabbitListener(queues = "userQueue")
    public void recevoir(UserNotificationDTO dto) {
        Notification notification = new Notification();
        notification.setUserId(dto.userId());
        notification.setEmail(dto.email());
        notification.setType(EventType.USER_CREATED);
        notification.setMessage(dto.message());
        notificationService.ajouterNotification(notification);
    }
}
