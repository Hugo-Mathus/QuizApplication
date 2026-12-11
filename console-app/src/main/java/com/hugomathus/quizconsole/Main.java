package com.hugomathus.quizconsole;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        QuizClient quizClient = new QuizClient("http://localhost:8080");
        ScoreClient scoreClient = new ScoreClient("http://localhost:8081");
        new ConsoleApplication(new QuizFacade(quizClient, scoreClient)).run();
    }
}
