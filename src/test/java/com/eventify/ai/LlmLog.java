package com.eventify.ai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LlmLog {

    private record Entry(String step, String system, String prompt, String response, long millis) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void add(String step, String system, String prompt, String response, long millis) {
        entries.add(new Entry(step, system, prompt, response, millis));
    }

    public int size() {
        return entries.size();
    }

    public void write(Path file, String model) throws IOException {
        StringBuilder text = new StringBuilder();
        text.append("# LLM prompt ve cevapları\n\n");
        text.append("Model: `").append(model).append("`, toplam ").append(entries.size()).append(" istek.\n\n");
        for (Entry entry : entries) {
            text.append("## ").append(entry.step())
                    .append(" (").append(entry.millis()).append(" ms)\n\n");
            text.append("### Sistem mesajı\n\n```text\n").append(entry.system()).append("\n```\n\n");
            text.append("### Prompt\n\n```text\n").append(entry.prompt()).append("\n```\n\n");
            text.append("### Cevap\n\n```json\n").append(entry.response()).append("\n```\n\n");
        }
        Files.createDirectories(file.getParent());
        Files.writeString(file, text.toString(), StandardCharsets.UTF_8);
    }
}
