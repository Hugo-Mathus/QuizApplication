package com.hugomathus.quizconsole;

import java.time.Duration;

public final class QuizFacade {

    private static final Duration DEFAULT_POLLING_INTERVAL = Duration.ofSeconds(1);
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);

    private final QuizClient quizClient;
    private final ScoreClient scoreClient;
    private final Duration pollingInterval;
    private final Duration timeout;

    public QuizFacade(QuizClient quizClient, ScoreClient scoreClient) {
        this(quizClient, scoreClient, DEFAULT_POLLING_INTERVAL, DEFAULT_TIMEOUT);
    }

    QuizFacade(QuizClient quizClient, ScoreClient scoreClient, Duration pollingInterval, Duration timeout) {
        if (quizClient == null || scoreClient == null || pollingInterval == null || timeout == null) {
            throw new IllegalArgumentException("Facade collaborators and timing values are required");
        }
        this.quizClient = quizClient;
        this.scoreClient = scoreClient;
        this.pollingInterval = pollingInterval;
        this.timeout = timeout;
    }

    public String createQuiz(int amount, String category, Difficulty difficulty) {
        return quizClient.createQuiz(amount, category, difficulty);
    }

    public QuestionView getCurrentQuestion(String quizId) {
        return quizClient.getCurrentQuestion(quizId);
    }

    public boolean submitAnswer(String quizId, int answer) {
        return quizClient.submitAnswer(quizId, answer);
    }

    public void submitQuiz(String quizId) {
        quizClient.submitQuiz(quizId);
    }

    public QuizResult getResults(String quizId) {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            try {
                return scoreClient.getResults(quizId);
            } catch (ResultNotReadyException exception) {
                waitBeforeRetry(deadline);
            }
        }
        throw new ResultTimeoutException();
    }

    private void waitBeforeRetry(long deadline) {
        long remainingNanos = deadline - System.nanoTime();
        long waitNanos = Math.min(pollingInterval.toNanos(), Math.max(remainingNanos, 0));
        if (waitNanos == 0) {
            return;
        }
        try {
            long millis = waitNanos / 1_000_000;
            int nanos = (int) (waitNanos % 1_000_000);
            Thread.sleep(millis, nanos);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Result polling was interrupted", exception);
        }
    }
}
