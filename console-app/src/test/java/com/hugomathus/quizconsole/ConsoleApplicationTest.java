package com.hugomathus.quizconsole;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleApplicationTest {

    @Test
    void repromptsForCategoryBeforeCallingQuizService() {
        assertEquals(List.of("17"), categoriesRequestedWith("1\nScience\n99\n17\nEasy\n"));
    }

    @Test
    void sendsAnyCategoryWhenTheFirstMenuOptionIsChosen() {
        assertEquals(List.of("Any Category"), categoriesRequestedWith("1\n0\nEasy\n"));
    }

    private List<String> categoriesRequestedWith(String answers) {
        List<String> requestedCategories = new ArrayList<>();
        QuizClient quizClient = new QuizClient("http://example.test") {
            @Override
            public String createQuiz(int amount, String category, Difficulty difficulty) {
                requestedCategories.add(category);
                throw new IllegalStateException("End of test");
            }
        };
        QuizFacade facade = new QuizFacade(quizClient, new ScoreClient("http://example.test"));

        try (Scanner input = new Scanner(answers)) {
            new ConsoleApplication(facade, input).run();
        }

        return requestedCategories;
    }
}
