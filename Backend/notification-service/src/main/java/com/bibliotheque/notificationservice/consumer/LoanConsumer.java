package com.bibliotheque.notificationservice.consumer;

import com.bibliotheque.notificationservice.config.RabbitMQConfig;
import com.bibliotheque.notificationservice.dto.LoanNotificationDTO;
import com.bibliotheque.notificationservice.entity.EventType;
import com.bibliotheque.notificationservice.entity.Notification;
import com.bibliotheque.notificationservice.service.INotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class LoanConsumer {

    private final INotificationService notificationService;

    public LoanConsumer(INotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitMQConfig.LOAN_QUEUE)
    public void recevoirNotification(LoanNotificationDTO dto) {
        System.out.println("===========================");
        System.out.println("    NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println(dto.message());

        Notification notification = new Notification();
        notification.setUserId(dto.userId());
        notification.setEmail(dto.email());
        notification.setType(EventType.LOAN_CREATED);
        notification.setMessage(dto.message());
        notificationService.ajouterNotification(notification);   // sentAt = maintenant
    }
}