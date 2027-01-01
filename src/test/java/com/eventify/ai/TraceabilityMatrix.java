package com.eventify.ai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TraceabilityMatrix {

    private static final Pattern REQUIREMENT = Pattern.compile("^\\| ([A-Z]-\\d+) \\|", Pattern.MULTILINE);
    private static final Pattern TAG = Pattern.compile("@Tag\\(\"([A-Z]-\\d+)\"\\)");
    private static final Pattern DISPLAY_NAME = Pattern.compile("@DisplayName\\(\"([^\"]+)\"\\)");
    private static final Pattern METHOD = Pattern.compile("^\\s*(?:public\\s+)?\\S+ \\w+\\(");

    private final Map<String, List<String>> testsByRequirement = new LinkedHashMap<>();

    private TraceabilityMatrix() {
    }

    public static TraceabilityMatrix build(String requirementsDocument, Path testRoot) throws IOException {
        TraceabilityMatrix matrix = new TraceabilityMatrix();
        Matcher requirement = REQUIREMENT.matcher(requirementsDocument);
        while (requirement.find()) {
            matrix.testsByRequirement.put(requirement.group(1), new ArrayList<>());
        }
        try (Stream<Path> files = Files.walk(testRoot)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java"))
                    .filter(path -> !path.toString().contains(Path.of("com", "eventify", "ai").toString())
                            || path.toString().contains(Path.of("com", "eventify", "ai", "generated").toString()))
                    .sorted()
                    .toList()) {
                matrix.readTestFile(file);
            }
        }
        return matrix;
    }

    public List<String> requirements() {
        return List.copyOf(testsByRequirement.keySet());
    }

    public List<String> testsOf(String code) {
        return testsByRequirement.getOrDefault(code, List.of());
    }

    public List<String> testFilesOf(String code) {
        return testsOf(code).stream().map(test -> test.substring(0, test.indexOf(':'))).distinct().toList();
    }

    public List<String> untested() {
        return testsByRequirement.entrySet().stream()
                .filter(entry -> entry.getValue().isEmpty())
                .map(Map.Entry::getKey)
                .toList();
    }

    public String describe() {
        return testsByRequirement.entrySet().stream()
                .map(entry -> "- " + entry.getKey() + ": "
                        + (entry.getValue().isEmpty() ? "test yok" : String.join("; ", entry.getValue())))
                .collect(Collectors.joining("\n"));
    }

    private void readTestFile(Path file) throws IOException {
        String fileName = file.getFileName().toString().replace(".java", "");
        List<String> tags = new ArrayList<>();
        String displayName = null;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            Matcher tag = TAG.matcher(line);
            while (tag.find()) {
                tags.add(tag.group(1));
            }
            Matcher name = DISPLAY_NAME.matcher(line);
            if (name.find()) {
                displayName = name.group(1);
            }
            if (line.contains(" class ") || line.startsWith("class ")) {
                tags.clear();
                displayName = null;
            } else if (METHOD.matcher(line).find() && !line.trim().startsWith("@")) {
                for (String code : tags) {
                    testsByRequirement.computeIfAbsent(code, key -> new ArrayList<>())
                            .add(fileName + ": " + (displayName == null ? line.trim() : displayName));
                }
                tags.clear();
                displayName = null;
            }
        }
    }
}
