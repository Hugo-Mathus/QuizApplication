package com.hugomathus.quizconsole;

import java.util.Scanner;

public final class ConsoleApplication {

    private final QuizFacade facade;
    private final Scanner scanner;

    public ConsoleApplication(QuizFacade facade) {
        this(facade, new Scanner(System.in));
    }

    ConsoleApplication(QuizFacade facade, Scanner scanner) {
        if (facade == null || scanner == null) {
            throw new IllegalArgumentException("Facade and scanner are required");
        }
        this.facade = facade;
        this.scanner = scanner;
    }

    public void run() {
        boolean continuePlaying = true;
        while (continuePlaying) {
            try {
                playQuiz();
            } catch (RuntimeException exception) {
                System.out.println("Unable to complete quiz: " + exception.getMessage());
                return;
            }
            System.out.println("Start another quiz? (y/n)");
            continuePlaying = scanner.hasNextLine() && scanner.nextLine().trim().equalsIgnoreCase("y");
        }
        System.out.println("Goodbye.");
    }

    private void playQuiz() {
        int amount = readAmount();
        System.out.println("Enter category or Any Category:");
        String category = scanner.nextLine().trim();
        Difficulty difficulty = readDifficulty();
        String quizId = facade.createQuiz(amount, category, difficulty);

        boolean complete = false;
        while (!complete) {
            QuestionView question = facade.getCurrentQuestion(quizId);
            displayQuestion(question);
            int answer = readAnswer(question.options().size());
            complete = facade.submitAnswer(quizId, answer);
        }

        submitWithRetry(quizId);
        QuizResult result = facade.getResults(quizId);
        displayResult(result);
    }

    private int readAmount() {
        while (true) {
            System.out.println("How many questions (1-10)?");
            String value = scanner.nextLine().trim();
            try {
                int amount = Integer.parseInt(value);
                if (amount >= 1 && amount <= 10) {
                    return amount;
                }
            } catch (NumberFormatException ignored) {
                // Reprompt invalid console input.
            }
            System.out.println("Please enter a number from 1 to 10.");
        }
    }

    private Difficulty readDifficulty() {
        while (true) {
            System.out.println("Enter difficulty (EASY, MEDIUM, HARD):");
            try {
                return Difficulty.valueOf(scanner.nextLine().trim().toUpperCase());
            } catch (IllegalArgumentException exception) {
                System.out.println("Please enter EASY, MEDIUM, or HARD.");
            }
        }
    }

    private int readAnswer(int optionCount) {
        while (true) {
            System.out.println("Enter an option number:");
            try {
                int answer = Integer.parseInt(scanner.nextLine().trim());
                if (answer >= 1 && answer <= optionCount) {
                    return answer;
                }
            } catch (NumberFormatException ignored) {
                // Reprompt invalid console input.
            }
            System.out.println("Please enter a valid displayed option number.");
        }
    }

    private void submitWithRetry(String quizId) {
        while (true) {
            try {
                facade.submitQuiz(quizId);
                System.out.println("Quiz submitted. Calculating results...");
                return;
            } catch (RuntimeException exception) {
                System.out.println("Submission failed. Retry or exit? (r/x)");
                if (!scanner.hasNextLine() || !scanner.nextLine().trim().equalsIgnoreCase("r")) {
                    throw exception;
                }
            }
        }
    }

    private void displayQuestion(QuestionView question) {
        System.out.println("Question " + question.questionNumber() + " of " + question.totalQuestions());
        System.out.println(question.text());
        for (int index = 0; index < question.options().size(); index++) {
            System.out.println((index + 1) + ". " + question.options().get(index));
        }
    }

    private void displayResult(QuizResult result) {
        System.out.println("Results");
        System.out.println("Correct: " + result.correctAnswers() + "/" + result.totalQuestions());
        System.out.println("Incorrect: " + result.incorrectAnswers());
        System.out.println("Points: " + result.pointsEarned() + "/" + result.maxPoints());
        System.out.println("Accuracy: " + result.accuracy() + "%");
    }
}
