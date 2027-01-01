package com.eventify.ai;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class PromptFile {

    static final Path FOLDER = Path.of("docs", "prompts", "ai-agent");
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{([A-Za-z]+)}}");

    private PromptFile() {
    }

    static String read(String name) {
        return fill(name, Map.of()).strip();
    }

    static String fill(String name, Map<String, ?> values) {
        String text = body(name);
        Matcher matcher = PLACEHOLDER.matcher(text);
        StringBuilder result = new StringBuilder();
        Set<String> used = new HashSet<>();
        while (matcher.find()) {
            String key = matcher.group(1);
            if (!values.containsKey(key)) {
                throw new IllegalStateException(name + ".md içindeki {{" + key + "}} için değer verilmedi");
            }
            used.add(key);
            matcher.appendReplacement(result, Matcher.quoteReplacement(String.valueOf(values.get(key))));
        }
        matcher.appendTail(result);
        Set<String> unused = new HashSet<>(values.keySet());
        unused.removeAll(used);
        if (!unused.isEmpty()) {
            throw new IllegalStateException(name + ".md içinde şu yer tutucular yok: " + unused);
        }
        return result.toString();
    }

    private static String body(String name) {
        Path file = FOLDER.resolve(name + ".md");
        String text;
        try {
            text = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
        } catch (IOException e) {
            throw new UncheckedIOException(file + " okunamadı", e);
        }
        if (text.startsWith("---\n")) {
            text = text.substring(text.indexOf("\n---\n", 4) + 5);
        }
        return text.strip() + "\n";
    }
}
