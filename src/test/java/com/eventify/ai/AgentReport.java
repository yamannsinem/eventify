package com.eventify.ai;

import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AgentReport {

    public static void write(Path file, String model, JsonNode coverage, List<ScenarioRun> runs,
                             int llmCalls, long seconds) throws IOException {
        long passed = runs.stream().filter(ScenarioRun::matched).count();
        long wrongExpectations = runs.stream().filter(run -> !run.matched() && !run.appBug()).count();
        long bugs = runs.stream().filter(ScenarioRun::appBug).count();
        boolean failed = runs.stream().anyMatch(run -> run.appBug() && run.scenario().critical());

        StringBuilder text = new StringBuilder();
        text.append("# AI Test Ajanı Raporu\n\n");
        text.append("| | |\n|---|---|\n");
        text.append("| Tarih | ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))).append(" |\n");
        text.append("| Model | `").append(model).append("` |\n");
        text.append("| LLM isteği | ").append(llmCalls).append(" |\n");
        text.append("| Süre | ").append(seconds).append(" sn |\n");
        text.append("| Senaryo | ").append(runs.size()).append(" (").append(passed).append(" geçti, ")
                .append(wrongExpectations).append(" beklenti hatalı, ").append(bugs).append(" uygulama hatası) |\n");
        text.append("| Sonuç | ").append(failed ? "❌ KALDI, kritik uygulama hatası var" : "✅ GEÇTİ").append(" |\n\n");

        text.append("## 1. Gereksinim kapsamı\n\n");
        text.append(coverage.path("ozet").asText()).append("\n\n");
        text.append("| Kod | Durum | İlgili testler | Eksik kalan |\n|---|---|---|---|\n");
        for (JsonNode item : coverage.path("gereksinimler")) {
            text.append("| ").append(item.path("kod").asText())
                    .append(" | ").append(statusIcon(item.path("durum").asText()))
                    .append(" | ").append(cell(join(item.path("ilgiliTestler"))))
                    .append(" | ").append(cell(item.path("eksik").asText())).append(" |\n");
        }

        text.append("\n## 2. Ajanın ürettiği senaryolar\n\n");
        text.append("| # | Senaryo | Gereksinim | Rol | İstek | Beklenen | Gerçek | Sonuç |\n|---|---|---|---|---|---|---|---|\n");
        for (ScenarioRun run : runs) {
            Scenario scenario = run.scenario();
            text.append("| ").append(scenario.id())
                    .append(" | ").append(cell(scenario.title())).append(scenario.critical() ? " **(kritik)**" : "")
                    .append(" | ").append(scenario.requirement())
                    .append(" | ").append(scenario.role())
                    .append(" | `").append(cell(scenario.request())).append("`")
                    .append(" | ").append(scenario.expected())
                    .append(" | ").append(run.actual())
                    .append(" | ").append(run.result()).append(" |\n");
        }

        List<ScenarioRun> mismatched = runs.stream().filter(run -> !run.matched()).toList();
        text.append("\n## 3. Farklı çıkan senaryoların değerlendirmesi\n\n");
        if (mismatched.isEmpty()) {
            text.append("Bütün senaryolarda uygulama beklendiği gibi davrandı.\n");
        }
        for (ScenarioRun run : mismatched) {
            text.append("- **").append(run.scenario().id()).append(" ").append(run.scenario().title()).append(":** ")
                    .append(run.verdict()).append(". ").append(run.explanation()).append("\n");
        }

        Files.createDirectories(file.getParent());
        Files.writeString(file, text.toString(), StandardCharsets.UTF_8);
    }

    private static String statusIcon(String status) {
        return switch (status) {
            case "TESTLI" -> "✅ Testli";
            case "ZAYIF" -> "⚠️ Zayıf";
            case "EKSIK" -> "❌ Eksik";
            default -> status;
        };
    }

    private static String join(JsonNode array) {
        StringBuilder text = new StringBuilder();
        for (JsonNode item : array) {
            if (!text.isEmpty()) {
                text.append("; ");
            }
            text.append(item.asText());
        }
        return text.toString();
    }

    private static String cell(String value) {
        return value == null ? "" : value.replace("|", "/").replace("\n", " ");
    }
}
