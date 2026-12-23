package com.eventify.ai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public record AgentConfig(String apiKey, String baseUrl, String model) {

    public static AgentConfig load() {
        Map<String, String> dotEnv = readDotEnv(Path.of(".env"));
        return new AgentConfig(
                value("LLM_API_KEY", dotEnv, ""),
                value("LLM_BASE_URL", dotEnv, "https://api.groq.com/openai/v1"),
                value("LLM_MODEL", dotEnv, "openai/gpt-oss-120b"));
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
