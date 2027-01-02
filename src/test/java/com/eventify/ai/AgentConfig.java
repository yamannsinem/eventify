package com.eventify.ai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record AgentConfig(String apiKey, String baseUrl, String model, List<String> fallbackModels, int tokensPerMinute) {

    public static AgentConfig load() {
        Map<String, String> dotEnv = readDotEnv(Path.of(".env"));
        return new AgentConfig(
                value("LLM_API_KEY", dotEnv, ""),
                value("LLM_BASE_URL", dotEnv, "https://generativelanguage.googleapis.com/v1beta/openai"),
                value("LLM_MODEL", dotEnv, "gemini-3.8-flash"),
                Arrays.stream(value("LLM_FALLBACK_MODELS", dotEnv, "gemini-3.6-flash,gemini-3.5-flash,gemini-3.5-flash-lite").split(","))
                        .map(String::trim).filter(name -> !name.isEmpty()).toList(),
                number(value("LLM_TOKENS_PER_MINUTE", dotEnv, "250000")));
    }

    public List<String> models() {
        List<String> models = new ArrayList<>();
        models.add(model);
        fallbackModels.stream().filter(name -> !models.contains(name)).forEach(models::add);
        return models;
    }

    public boolean hasApiKey() {
        return !apiKey.isBlank();
    }

    private static String value(String name, Map<String, String> dotEnv, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = dotEnv.get(name);
        }
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    private static int number(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 8000;
        }
    }

    private static Map<String, String> readDotEnv(Path file) {
        Map<String, String> values = new HashMap<>();
        if (!Files.exists(file)) {
            return values;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                int index = line.indexOf('=');
                if (index > 0 && !line.startsWith("#")) {
                    values.put(line.substring(0, index).trim(), line.substring(index + 1).trim());
                }
            }
        } catch (IOException e) {
            return values;
        }
        return values;
    }
}
