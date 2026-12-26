package com.eventify.ai;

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

    private static final String SYSTEM = "Sen deneyimli bir yazılım test mühendisisin. Türkçe yaz. "
            + "Cevabın yalnızca geçerli bir JSON nesnesi olsun, JSON dışında hiçbir şey yazma.";
    private static final int TOKENS_PER_MINUTE = 8000;
    private static final int RESERVED_TOKENS = 300;
    private static final double CHARS_PER_TOKEN = 2.8;
    private static final int MAX_ANSWER_TOKENS = 4500;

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
        ObjectNode body = mapper.createObjectNode();
        body.put("model", config.model());
        body.put("temperature", 0);
        int answerTokens = answerBudget(prompt);
        body.put("max_completion_tokens", answerTokens);
        if (config.model().contains("gpt-oss")) {
            body.put("reasoning_effort", reasoningEffort);
        }
        body.putObject("response_format").put("type", "json_object");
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

    static int answerBudget(String prompt) {
        int promptTokens = (int) Math.ceil((SYSTEM.length() + prompt.length()) / CHARS_PER_TOKEN);
        return Math.max(1000, Math.min(MAX_ANSWER_TOKENS, TOKENS_PER_MINUTE - RESERVED_TOKENS - promptTokens));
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
