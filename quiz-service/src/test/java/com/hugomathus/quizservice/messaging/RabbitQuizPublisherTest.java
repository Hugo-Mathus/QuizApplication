package com.hugomathus.quizservice.messaging;

import com.hugomathus.quizservice.quiz.Difficulty;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RabbitQuizPublisherTest {

    @Test
    void acceptsConfirmedAndRoutablePublication() {
        RabbitTemplate template = new FakeRabbitTemplate(true, false);
        RabbitQuizPublisher publisher = new RabbitQuizPublisher(template);

        assertDoesNotThrow(() -> publisher.publish(submission()));
    }

    @Test
    void rejectsNegativeConfirmation() {
        RabbitTemplate template = new FakeRabbitTemplate(false, false);
        RabbitQuizPublisher publisher = new RabbitQuizPublisher(template);

        assertThrows(IllegalStateException.class, () -> publisher.publish(submission()));
    }

    @Test
    void rejectsUnroutablePublication() {
        RabbitTemplate template = new FakeRabbitTemplate(true, true);
        RabbitQuizPublisher publisher = new RabbitQuizPublisher(template);

        assertThrows(IllegalStateException.class, () -> publisher.publish(submission()));
    }

    private QuizSubmitted submission() {
        return new QuizSubmitted("quiz-1", "Science", Difficulty.EASY, 1, List.of(1), List.of(1));
    }

    private static final class FakeRabbitTemplate extends RabbitTemplate {
        private final boolean acknowledged;
        private final boolean returned;

        private FakeRabbitTemplate(boolean acknowledged, boolean returned) {
            this.acknowledged = acknowledged;
            this.returned = returned;
        }

        @Override
        public void convertAndSend(String exchange, String routingKey, Object message, CorrelationData correlationData) {
            if (returned) {
                correlationData.setReturned(new ReturnedMessage(null, 312, "NO_ROUTE", exchange, routingKey));
            }
            correlationData.getFuture().complete(
                    new CorrelationData.Confirm(acknowledged, acknowledged ? null : "rejected"));
        }
    }
}
