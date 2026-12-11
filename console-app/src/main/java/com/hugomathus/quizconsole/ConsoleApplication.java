package com.hugomathus.quizconsole;

import java.util.List;
import java.util.Scanner;

public final class ConsoleApplication {

    private static final String ANY_CATEGORY = "Any Category";
    // IDs and labels from the Open Trivia Database category catalog.
    private static final List<Category> CATEGORIES = List.of(
            new Category("9", "General Knowledge"),
            new Category("10", "Entertainment: Books"),
            new Category("11", "Entertainment: Film"),
            new Category("12", "Entertainment: Music"),
            new Category("13", "Entertainment: Musicals & Theatres"),
            new Category("14", "Entertainment: Television"),
            new Category("15", "Entertainment: Video Games"),
            new Category("16", "Entertainment: Board Games"),
            new Category("17", "Science & Nature"),
            new Category("18", "Science: Computers"),
            new Category("19", "Science: Mathematics"),
            new Category("20", "Mythology"),
            new Category("21", "Sports"),
            new Category("22", "Geography"),
            new Category("23", "History"),
            new Category("24", "Politics"),
            new Category("25", "Art"),
            new Category("26", "Celebrities"),
            new Category("27", "Animals"),
            new Category("28", "Vehicles"),
            new Category("29", "Entertainment: Comics"),
            new Category("30", "Science: Gadgets"),
            new Category("31", "Entertainment: Japanese Anime & Manga"),
            new Category("32", "Entertainment: Cartoon & Animations"));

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
        String category = readCategory();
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

    private String readCategory() {
        System.out.println("Categories");
        System.out.println("0. " + ANY_CATEGORY);
        for (Category category : CATEGORIES) {
            System.out.println(category.id() + ". " + category.name());
        }

        while (true) {
            System.out.println("Choose a category number from the menu:");
            String choice = scanner.nextLine().trim();
            if (choice.equals("0") || choice.equalsIgnoreCase(ANY_CATEGORY)) {
                return ANY_CATEGORY;
            }
            if (CATEGORIES.stream().anyMatch(category -> category.id().equals(choice))) {
                return choice;
            }
            System.out.println("Please choose one of the displayed category numbers.");
        }
    }

    private record Category(String id, String name) {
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
