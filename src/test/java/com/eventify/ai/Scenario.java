package com.eventify.ai;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record Scenario(String id, String title, String requirement, String role, String method, String path,
                       Map<String, List<String>> form, boolean csrf, int expectedStatus,
                       String expectedRedirect, boolean critical, String reason) {

    public static Scenario from(JsonNode node) {
        Map<String, List<String>> form = new LinkedHashMap<>();
        node.path("form").fields().forEachRemaining(field -> {
            List<String> values = new ArrayList<>();
            if (field.getValue().isArray()) {
                field.getValue().forEach(value -> values.add(value.asText()));
            } else {
                values.add(field.getValue().asText());
            }
            form.put(field.getKey(), values);
        });
        String redirect = node.path("beklenenYonlendirme").asText("");
        return new Scenario(
                node.path("id").asText(),
                node.path("baslik").asText(),
                node.path("gereksinim").asText(),
                node.path("rol").asText().toUpperCase(),
                node.path("metod").asText("GET").toUpperCase(),
                node.path("yol").asText(),
                form,
                node.path("csrf").asBoolean(true),
                node.path("beklenenDurum").asInt(),
                redirect.isBlank() || redirect.equals("null") ? null : redirect,
                node.path("kritik").asBoolean(false),
                node.path("gerekce").asText());
    }

    public String request() {
        String text = method + " " + path;
        if (!form.isEmpty()) {
            text += " " + form;
        }
        if (!csrf) {
            text += " (CSRF yok)";
        }
        return text;
    }

    public String expected() {
        return expectedRedirect == null ? String.valueOf(expectedStatus) : expectedStatus + " → " + expectedRedirect;
    }
}
