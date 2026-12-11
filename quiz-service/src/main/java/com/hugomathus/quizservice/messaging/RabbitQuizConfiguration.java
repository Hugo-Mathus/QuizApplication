package com.hugomathus.quizservice.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitQuizConfiguration {

    public static final String QUEUE_NAME = "quiz.submissions";
    public static final String EXCHANGE_NAME = "quiz.events";
    public static final String ROUTING_KEY = "quiz.submitted";

    @Bean
    Queue quizSubmissionQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    DirectExchange quizEventsExchange() {
        return new DirectExchange(EXCHANGE_NAME);
    }

    @Bean
    Binding quizSubmissionBinding(Queue quizSubmissionQueue, DirectExchange quizEventsExchange) {
        return BindingBuilder.bind(quizSubmissionQueue)
                .to(quizEventsExchange)
                .with(ROUTING_KEY);
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter()); //converts JSON to Java and vice versa
        rabbitTemplate.setMandatory(true);
        return rabbitTemplate;
    }
}
