package com.hugomathus.quizconsole;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuizClientTest {

    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/quizzes", this::respond);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void exchangesApprovedQuizJsonShapes() {
        QuizClient client = new QuizClient("http://localhost:" + server.getAddress().getPort());

        String quizId = client.createQuiz(1, "Science", Difficulty.MEDIUM);
        QuestionView question = client.getCurrentQuestion(quizId);
        boolean complete = client.submitAnswer(quizId, 2);
        client.submitQuiz(quizId);

        assertEquals("quiz-1", quizId);
        assertEquals("Question", question.text());
        assertEquals(2, question.options().size());
        assertTrue(complete);
    }

    private void respond(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String response;
        int status = 200;
        if ("POST".equals(exchange.getRequestMethod()) && "/api/quizzes".equals(path)) {
            response = "{\"quizId\":\"quiz-1\"}";
            status = 201;
        } else if (path.endsWith("/question")) {
            response = "{\"questionNumber\":1,\"totalQuestions\":1,\"text\":\"Question\",\"options\":[\"A\",\"B\"]}";
        } else if (path.endsWith("/answers")) {
            response = "{\"complete\":true}";
        } else if (path.endsWith("/submit")) {
            response = "";
            status = 202;
        } else {
            response = "{}";
            status = 404;
        }
        byte[] body = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
