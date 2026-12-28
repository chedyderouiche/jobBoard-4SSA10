package com.bibliotheque.notificationservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String LOAN_QUEUE = "loanQueue";

    @Bean
    public Queue loanQueue() {
        return new Queue(LOAN_QUEUE, true);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    public static final String FINE_QUEUE = "fineQueue";

    @Bean
    public Queue fineQueue() {
        return new Queue(FINE_QUEUE, true);
    }

    public static final String RESERVATION_QUEUE = "reservationQueue";

    @Bean
    public Queue reservationQueue() {
        return new Queue(RESERVATION_QUEUE, true);
    }
}
