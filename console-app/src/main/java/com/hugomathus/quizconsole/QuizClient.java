package com.hugomathus.quizconsole;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class QuizClient {

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public QuizClient(String baseUrl) {
        this(baseUrl, HttpClient.newHttpClient(), new ObjectMapper());
    }

    QuizClient(String baseUrl, HttpClient httpClient, ObjectMapper objectMapper) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("Quiz Service base URL must not be blank");
        }
        this.baseUrl = trimTrailingSlash(baseUrl);
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    public String createQuiz(int amount, String category, Difficulty difficulty) {
        try {
            String body = objectMapper.writeValueAsString(new CreateQuizRequest(amount, category, difficulty));
            JsonNode response = send("POST", "/api/quizzes", body, 201);
            return requiredText(response, "quizId");
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to encode quiz request", exception);
        }
    }

    public QuestionView getCurrentQuestion(String quizId) {
        JsonNode response = send("GET", "/api/quizzes/" + quizId + "/question", null, 200);
        return new QuestionView(
                response.get("questionNumber").asInt(),
                response.get("totalQuestions").asInt(),
                requiredText(response, "text"),
                readTextList(response, "options"));
    }

    public boolean submitAnswer(String quizId, int answer) {
        try {
            String body = objectMapper.writeValueAsString(new AnswerRequest(answer));
            return send("POST", "/api/quizzes/" + quizId + "/answers", body, 200)
                    .get("complete").asBoolean();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to encode answer request", exception);
        }
    }

    public void submitQuiz(String quizId) {
        send("POST", "/api/quizzes/" + quizId + "/submit", null, 202);
    }

    private JsonNode send(String method, String path, String body, int expectedStatus) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Accept", "application/json");
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }

        try {
            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != expectedStatus) {
                throw new IllegalStateException("Quiz Service returned HTTP status " + response.statusCode());
            }
            if (response.body().isBlank()) {
                return objectMapper.createObjectNode();
            }
            return objectMapper.readTree(response.body());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Quiz Service request was interrupted", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Quiz Service request failed", exception);
        }
    }

    private static String requiredText(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || !value.isTextual()) {
            throw new IllegalStateException("Quiz Service response is missing " + field);
        }
        return value.asText();
    }

    private static List<String> readTextList(JsonNode node, String field) {
        JsonNode values = node.get(field);
        if (values == null || !values.isArray()) {
            throw new IllegalStateException("Quiz Service response is missing " + field);
        }
        return java.util.stream.StreamSupport.stream(values.spliterator(), false)
                .map(JsonNode::asText)
                .toList();
    }

    private static String trimTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private record CreateQuizRequest(int amount, String category, Difficulty difficulty) {
    }

    private record AnswerRequest(int answer) {
    }
}
