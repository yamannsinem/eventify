package com.eventify.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class LlmClient {

    private static final String SYSTEM = PromptFile.read("system-message");
    private static final int RESERVED_TOKENS = 300;
    private static final double CHARS_PER_TOKEN = 2.8;
    private static final int MAX_ANSWER_TOKENS = 16000;

    private final AgentConfig config;
    private final LlmLog log;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();

    public LlmClient(AgentConfig config, LlmLog log) {
        this.config = config;
        this.log = log;
    }

    public JsonNode askJson(String step, String prompt) throws IOException, InterruptedException {
        return askJson(step, prompt, "low");
    }

    public JsonNode askJson(String step, String prompt, String reasoningEffort) throws IOException, InterruptedException {
        RuntimeException last = null;
        for (String model : config.models()) {
            String name = model.equals(config.model()) ? step : step + " · yedek model " + model;
            for (int attempt = 1; attempt <= 2; attempt++) {
                try {
                    return askJson(attempt == 1 ? name : name + " · bozuk JSON sonrası tekrar", prompt, reasoningEffort, model);
                } catch (ModelBusyException e) {
                    last = e;
                    break;
                } catch (JsonProcessingException e) {
                    last = new IllegalStateException("LLM geçerli JSON döndürmedi (" + model + "): " + e.getOriginalMessage(), e);
                }
            }
        }
        throw last;
    }

    private JsonNode askJson(String step, String prompt, String reasoningEffort, String model) throws IOException, InterruptedException {
        ObjectNode body = mapper.createObjectNode();
        boolean gemini = model.startsWith("gemini");
        body.put("model", model);
        int answerTokens = answerBudget(prompt);
        body.put("max_tokens", answerTokens);
        if (gemini) {
            body.put("reasoning_effort", "low");
        } else {
            body.put("temperature", 0);
            body.putObject("response_format").put("type", "json_object");
        }
        if (model.contains("gpt-oss")) {
            body.put("reasoning_effort", reasoningEffort);
        }
        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", SYSTEM);
        messages.addObject().put("role", "user").put("content", prompt);

        HttpRequest request = HttpRequest.newBuilder(URI.create(config.baseUrl() + "/chat/completions"))
                .timeout(Duration.ofSeconds(120))
                .header("Authorization", "Bearer " + config.apiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();

        long start = System.currentTimeMillis();
        HttpResponse<String> response = send(request);
        JsonNode choice = mapper.readTree(response.body()).path("choices").path(0);
        String content = choice.path("message").path("content").asText();
        log.add(step, SYSTEM, prompt, content, System.currentTimeMillis() - start);
        if (choice.path("finish_reason").asText().equals("length")) {
            throw new IllegalStateException("LLM cevabı " + answerTokens + " token sınırında yarıda kesildi");
        }
        return mapper.readTree(extractJson(content));
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = null;
        for (int attempt = 1; attempt <= 4; attempt++) {
            try {
                response = http.send(request, HttpResponse.BodyHandlers.ofString());
            } catch (IOException e) {
                if (attempt == 4) {
                    throw e;
                }
                Thread.sleep(attempt * 10_000L);
                continue;
            }
            if (response.statusCode() == 200) {
                return response;
            }
            if (response.statusCode() == 503 && attempt >= 2) {
                throw new ModelBusyException("LLM modeli yoğun (503): " + response.body());
            }
            if (response.statusCode() == 429 && response.body().contains("PerDay")) {
                throw new ModelBusyException("LLM modelinin günlük kotası doldu (429): " + response.body());
            }
            boolean retry = response.statusCode() == 429 || response.statusCode() >= 500
                    || response.body().contains("json_validate_failed");
            if (!retry) {
                throw new IllegalStateException("LLM isteği reddedildi (" + response.statusCode() + "): " + response.body());
            }
            long waitSeconds = response.headers().firstValue("retry-after")
                    .map(LlmClient::toSeconds).orElse(attempt * 10L);
            Thread.sleep(Math.min(waitSeconds, 60) * 1000);
        }
        throw new IllegalStateException("LLM 4 denemede geçerli cevap vermedi, son cevap (" + response.statusCode() + "): " + response.body());
    }

    int answerBudget(String prompt) {
        int promptTokens = (int) Math.ceil((SYSTEM.length() + prompt.length()) / CHARS_PER_TOKEN);
        return Math.max(1000, Math.min(MAX_ANSWER_TOKENS, config.tokensPerMinute() - RESERVED_TOKENS - promptTokens));
    }

    static class ModelBusyException extends IllegalStateException {
        ModelBusyException(String message) {
            super(message);
        }
    }

    private static long toSeconds(String value) {
        try {
            return (long) Math.ceil(Double.parseDouble(value));
        } catch (NumberFormatException e) {
            return 10;
        }
    }

    static String extractJson(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        return start >= 0 && end > start ? text.substring(start, end + 1) : text;
    }
}
