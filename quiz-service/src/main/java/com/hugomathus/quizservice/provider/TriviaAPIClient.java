package com.hugomathus.quizservice.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hugomathus.quizservice.quiz.Difficulty;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TriviaAPIClient {

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public TriviaAPIClient(String baseUrl) {
        this(baseUrl, HttpClient.newHttpClient(), new ObjectMapper());
    }

    TriviaAPIClient(String baseUrl, HttpClient httpClient, ObjectMapper objectMapper) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("Trivia API base URL must not be blank");
        }
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    public List<TriviaQuestion> fetchQuestions(int amount, String category, Difficulty difficulty) {
        validateRequest(amount, category, difficulty);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(buildRequestUrl(amount, category, difficulty)))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Trivia API returned HTTP status " + response.statusCode());
            }
            return parseResponse(response.body());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Unable to retrieve trivia questions", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to retrieve trivia questions", exception);
        }
    }

    private String buildRequestUrl(int amount, String category, Difficulty difficulty) {
        StringBuilder url = new StringBuilder(baseUrl)
                .append("/api.php?amount=")
                .append(amount)
                .append("&difficulty=")
                .append(difficulty.name().toLowerCase())
                .append("&encode=url3986");

        if (!isAnyCategory(category)) {
            url.append("&category=").append(URLEncoder.encode(category.trim(), StandardCharsets.UTF_8));
        }
        return url.toString();
    }

    private List<TriviaQuestion> parseResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            int responseCode = requiredInt(root, "response_code");
            if (responseCode != 0) {
                throw new IllegalStateException("Trivia API response code was " + responseCode);
            }

            JsonNode results = root.get("results");
            if (results == null || !results.isArray()) {
                throw new IllegalStateException("Trivia API response did not contain a results array");
            }

            List<TriviaQuestion> questions = new ArrayList<>();
            for (JsonNode result : results) {
                questions.add(new TriviaQuestion(
                        requiredText(result, "type"),
                        requiredText(result, "category"),
                        requiredText(result, "difficulty"),
                        requiredText(result, "question"),
                        requiredText(result, "correct_answer"),
                        requiredTextList(result, "incorrect_answers")));
            }
            return List.copyOf(questions);
        } catch (IOException exception) {
            throw new IllegalStateException("Trivia API returned malformed JSON", exception);
        }
    }

    private static void validateRequest(int amount, String category, Difficulty difficulty) {
        if (amount < 1 || amount > 10) {
            throw new IllegalArgumentException("Amount must be between 1 and 10");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank");
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty must not be null");
        }
    }

    private static boolean isAnyCategory(String category) {
        return "Any Category".equalsIgnoreCase(category.trim());
    }

    private static String requiredText(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw new IllegalStateException("Trivia API response is missing " + field);
        }
        return value.asText();
    }

    private static int requiredInt(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || !value.canConvertToInt()) {
            throw new IllegalStateException("Trivia API response is missing " + field);
        }
        return value.asInt();
    }

    private static List<String> requiredTextList(JsonNode node, String field) {
        JsonNode values = node.get(field);
        if (values == null || !values.isArray()) {
            throw new IllegalStateException("Trivia API response is missing " + field);
        }
        List<String> result = new ArrayList<>();
        for (JsonNode value : values) {
            if (!value.isTextual() || value.asText().isBlank()) {
                throw new IllegalStateException("Trivia API response contains an invalid " + field);
            }
            result.add(value.asText());
        }
        return List.copyOf(result);
    }
}
