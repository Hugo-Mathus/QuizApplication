package com.hugomathus.quizservice.messaging;

import com.hugomathus.quizservice.application.QuizPublisher;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

public final class RabbitQuizPublisher implements QuizPublisher {

    private static final Duration CONFIRM_TIMEOUT = Duration.ofSeconds(5);

    private final RabbitTemplate rabbitTemplate;

    public RabbitQuizPublisher(RabbitTemplate rabbitTemplate) {
        if (rabbitTemplate == null) {
            throw new IllegalArgumentException("Rabbit template must not be null");
        }
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publish(QuizSubmitted submission) {
        CorrelationData correlationData = new CorrelationData(submission.quizId());
        try {
            rabbitTemplate.convertAndSend(
                    RabbitQuizConfiguration.EXCHANGE_NAME,
                    RabbitQuizConfiguration.ROUTING_KEY,
                    submission,
                    correlationData);

            CorrelationData.Confirm confirm = correlationData.getFuture()
                    .get(CONFIRM_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
            if (!confirm.isAck()) {
                throw new IllegalStateException("RabbitMQ rejected the submission: " + confirm.getReason());
            }
            if (correlationData.getReturned() != null) {
                throw new IllegalStateException("RabbitMQ could not route the submission");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("RabbitMQ publication was interrupted", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("RabbitMQ publication failed", exception);
        }
    }
}
