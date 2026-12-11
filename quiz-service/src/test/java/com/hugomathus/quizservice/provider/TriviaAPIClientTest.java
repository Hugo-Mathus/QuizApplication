package com.hugomathus.quizservice.provider;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import com.hugomathus.quizservice.quiz.Difficulty;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TriviaAPIClientTest {

    private HttpServer server;
    private String lastRequestPath;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api.php", this::respondWithQuestion);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void parsesResponseAndOmitsAnyCategoryFilter() {
        TriviaAPIClient client = new TriviaAPIClient("http://localhost:" + server.getAddress().getPort());

        List<TriviaQuestion> questions = client.fetchQuestions(1, "Any Category", Difficulty.MEDIUM);

        assertEquals(1, questions.size());
        assertEquals("multiple", questions.get(0).getType());
        assertEquals("Which%20answer%3F", questions.get(0).getQuestion());
        assertEquals("Correct", questions.get(0).getCorrectAnswer());
        assertTrue(lastRequestPath.contains("amount=1"));
        assertTrue(lastRequestPath.contains("difficulty=medium"));
        assertTrue(lastRequestPath.contains("encode=url3986"));
        assertTrue(!lastRequestPath.contains("category="));
    }

    @Test
    void includesCategoryFilterWhenProvided() {
        TriviaAPIClient client = new TriviaAPIClient("http://localhost:" + server.getAddress().getPort());

        client.fetchQuestions(2, "18", Difficulty.HARD);

        assertTrue(lastRequestPath.contains("amount=2"));
        assertTrue(lastRequestPath.contains("category=18"));
        assertTrue(lastRequestPath.contains("difficulty=hard"));
    }

    private void respondWithQuestion(HttpExchange exchange) throws IOException {
        lastRequestPath = exchange.getRequestURI().toString();
        String response = """
                {
                  "response_code": 0,
                  "results": [
                    {
                      "type": "multiple",
                      "category": "Science",
                      "difficulty": "medium",
                      "question": "Which%20answer%3F",
                      "correct_answer": "Correct",
                      "incorrect_answers": ["Wrong%201", "Wrong%202", "Wrong%203"]
                    }
                  ]
                }
                """;
        byte[] body = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
