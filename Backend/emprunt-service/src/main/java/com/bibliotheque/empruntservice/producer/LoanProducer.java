package com.bibliotheque.empruntservice.producer;

import com.bibliotheque.empruntservice.dto.LoanNotificationDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class LoanProducer {

    private final RabbitTemplate rabbitTemplate;

    public LoanProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(LoanNotificationDTO notification) {
        rabbitTemplate.convertAndSend("loanQueue", notification);
        System.out.println("Notification envoyee a RabbitMQ : " + notification.message());
    }
}