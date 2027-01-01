package com.eventify.ai;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.opentest4j.TestAbortedException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@DisplayName("AI kapsam ajanı")
class AiCoverageAgent {

    private static final Path OUTPUT = Path.of("target", "ai-agent");
    private static final Path JACOCO = Path.of("target", "site", "jacoco", "jacoco.xml");
    private static final Path GENERATED = Path.of("src", "test", "java", "com", "eventify", "ai", "generated");
    private static final Path PROMPTS = Path.of(".github", "prompts");
    private static final Path REQUIREMENTS = Path.of("docs", "02-functional-requirements.md");
    private static final int MAX_ATTEMPTS = 3;
    private static final Pattern REQUIREMENT_ROW = Pattern.compile("^\\| ((?:F|G|D)-\\d\\d) \\| ([^|]+) \\|(?: ([^|]+) \\|)?$", Pattern.MULTILINE);
    private static final Pattern CLASS_NAME = Pattern.compile("\\bclass\\s+(\\w+)");
    private static final Path MODULE_DOCS = Path.of("docs", "modules");
    private static final Map<String, String> MODULES = Map.of(
            "user", "user-management", "event", "event-catalog", "ticket", "ticketing",
            "follow", "notification", "contact", "contact-support", "common", "user-management");

    record Outcome(CoverageReport.ClassGap target, String testClass, boolean accepted, int attempts, int tests,
                   int sentLines, int sourceLines, int promptChars, String note) {
    }

    @TestFactory
    Stream<DynamicTest> coverageGaps() throws Exception {
        AgentConfig config = AgentConfig.load();
        if (Boolean.getBoolean("ai.required")) {
            assertTrue(config.hasApiKey(), "LLM_API_KEY tanımlı değil, AI kapsam ajanı çalıştırılamadı");
        }
        assumeTrue(config.hasApiKey(), "LLM_API_KEY tanımlı olmadığı için AI kapsam ajanı atlandı");
        assertTrue(Files.exists(JACOCO), "JaCoCo raporu yok, önce testler ve jacoco:report çalışmalı: " + JACOCO);

        long start = System.currentTimeMillis();
        CoverageReport report = CoverageReport.read(JACOCO);
        int limit = Integer.getInteger("ai.coverage.targets", 3);
        List<CoverageReport.ClassGap> targets = report.gaps().stream().limit(limit).toList();

        Map<String, String[]> requirements = requirements(Files.readString(REQUIREMENTS, StandardCharsets.UTF_8));

        LlmLog log = new LlmLog();
        LlmClient llm = new LlmClient(config, log);
        List<Outcome> outcomes = new ArrayList<>();
        try {
            for (CoverageReport.ClassGap target : targets) {
                outcomes.add(cover(target, llm, requirements));
            }
        } finally {
            Files.createDirectories(OUTPUT);
            log.write(OUTPUT.resolve("kapsam-llm-kayitlari.md"), config.model());
            Files.writeString(OUTPUT.resolve("kapsam-raporu.md"),
                    reportText(report, outcomes, config.model(), log.size(), System.currentTimeMillis() - start),
                    StandardCharsets.UTF_8);
        }

        Stream<DynamicTest> summary = Stream.of(DynamicTest.dynamicTest(String.format(
                "JaCoCo kapsamı: satır %%%.1f, dal %%%.1f, kapsanmayan sınıf %d", report.linePercent(),
                report.branchPercent(), report.gaps().size()), () -> { }));
        Stream<DynamicTest> results = outcomes.stream().map(outcome -> DynamicTest.dynamicTest(
                outcome.target().simpleName() + " → " + outcome.testClass(), () -> {
                    if (!outcome.accepted()) {
                        throw new TestAbortedException("Test yazılamadı: " + outcome.note());
                    }
                }));
        return Stream.concat(summary, results);
    }

    private Outcome cover(CoverageReport.ClassGap target, LlmClient llm, Map<String, String[]> requirements) throws Exception {
        String testClass = nextTestClassName(target.simpleName());
        String code = Files.readString(Path.of(target.sourcePath()), StandardCharsets.UTF_8).replace("\r\n", "\n");
        GapCode.Snippet snippet = GapCode.extract(code, target);
        String types = TypeSignatures.describe(Class.forName(target.className()), code, snippet.plain());
        String annotated = snippet.annotated();
        String gaps = target.methods().stream().map(gap -> "- " + gap.describe()).collect(Collectors.joining("\n"));
        GeneratedTestRunner runner = new GeneratedTestRunner(OUTPUT.resolve("kapsam-calisma").resolve(testClass));

        Map<String, Object> values = new LinkedHashMap<>();
        values.put("hedefSinif", target.className());
        values.put("hedefBasit", target.simpleName());
        values.put("testSinifi", testClass);
        values.put("eksikMetotlar", gaps);
        values.put("gereksinimler", moduleRequirements(target, requirements));
        values.put("kaynakYolu", target.sourcePath());
        values.put("eksikKod", annotated);
        values.put("tipler", types);
        String prompt = PromptFile.fill("unit-test-generation", values);
        int sent = snippet.lineCount();
        int total = snippet.sourceLineCount();

        JsonNode answer;
        try {
            answer = llm.askJson("Kapsam · " + target.simpleName() + " için test yazımı", prompt, "medium");
        } catch (Exception e) {
            return new Outcome(target, testClass, false, 0, 0, sent, total, prompt.length(), "LLM cevap vermedi: " + e.getMessage());
        }

        String problems = "";
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String candidate = clean(answer.path("kod").asText());
            problems = rules(candidate, testClass, target.simpleName());
            GeneratedTestRunner.Result result = null;
            if (problems.isEmpty()) {
                result = runner.check(testClass, candidate);
                problems = result.passed() ? "" : (result.compiled() ? "Başarısız testler:\n" : "Derleme hataları:\n") + result.problems();
            }
            if (problems.isEmpty()) {
                save(testClass, candidate, answer.path("testler"), target, requirements);
                return new Outcome(target, testClass, true, attempt, (int) result.found(), sent, total, prompt.length(),
                        attempt == 1 ? "ilk denemede geçti" : (attempt - 1) + " düzeltmeyle geçti");
            }
            if (attempt == MAX_ATTEMPTS) {
                break;
            }
            Map<String, Object> fix = new LinkedHashMap<>();
            fix.put("hedefSinif", target.className());
            fix.put("testSinifi", testClass);
            fix.put("hatalar", problems);
            fix.put("kod", candidate);
            fix.put("kaynakYolu", target.sourcePath());
            fix.put("eksikKod", annotated);
            fix.put("tipler", types);
            try {
                answer = llm.askJson("Kapsam · " + target.simpleName() + " düzeltme " + attempt,
                        PromptFile.fill("unit-test-fix", fix), "medium");
            } catch (Exception e) {
                return new Outcome(target, testClass, false, attempt, 0, sent, total, prompt.length(),
                        "LLM düzeltme cevabı vermedi: " + e.getMessage());
            }
        }
        return new Outcome(target, testClass, false, MAX_ATTEMPTS, 0, sent, total, prompt.length(), firstLine(problems));
    }

    static String clean(String code) {
        String text = code.replace("\r\n", "\n").strip();
        text = text.replaceAll("(?s)/\\*.*?\\*/\\s*\\n?", "");
        text = text.replaceAll("(?m)^\\s*//.*\\n", "");
        text = text.replaceAll("(?m)([;{}])[ \\t]*//[^\"\\n]*$", "$1");
        return text + "\n";
    }

    static String rules(String code, String testClass, String targetName) {
        List<String> problems = new ArrayList<>();
        if (!code.contains("package " + GeneratedTestRunner.PACKAGE + ";")) {
            problems.add("Paket `" + GeneratedTestRunner.PACKAGE + "` olmalı.");
        }
        Matcher name = CLASS_NAME.matcher(code);
        if (!name.find() || !name.group(1).equals(testClass)) {
            problems.add("Sınıf adı `" + testClass + "` olmalı.");
        }
        if (!code.contains("@Test")) {
            problems.add("En az bir `@Test` metodu olmalı.");
        }
        if (!code.contains(targetName)) {
            problems.add("Test `" + targetName + "` sınıfını kullanmalı.");
        }
        for (String banned : List.of("@SpringBootTest", "@WebMvcTest", "MockMvc", "Thread.sleep", "System.out", "@Disabled")) {
            if (code.contains(banned)) {
                problems.add("`" + banned + "` kullanılmamalı.");
            }
        }
        return problems.stream().map(problem -> "- " + problem).collect(Collectors.joining("\n"));
    }

    private static String nextTestClassName(String simpleName) {
        String name = simpleName + "AiTest";
        for (int index = 2; Files.exists(GENERATED.resolve(name + ".java")); index++) {
            name = simpleName + "Ai" + index + "Test";
        }
        return name;
    }

    private static String moduleRequirements(CoverageReport.ClassGap target, Map<String, String[]> all) throws Exception {
        String module = MODULES.get(target.className().split("\\.")[2]);
        Set<String> codes = new LinkedHashSet<>();
        if (module != null) {
            codes.addAll(requirements(Files.readString(MODULE_DOCS.resolve(module + ".md"), StandardCharsets.UTF_8)).keySet());
        }
        all.keySet().stream().filter(code -> code.startsWith("G-") || codes.isEmpty()).forEach(codes::add);
        return codes.stream().filter(all::containsKey)
                .map(code -> "- " + code + " " + all.get(code)[0])
                .collect(Collectors.joining("\n"));
    }

    private void save(String testClass, String code, JsonNode tests, CoverageReport.ClassGap target,
                      Map<String, String[]> requirements) throws Exception {
        Files.createDirectories(GENERATED);
        Files.writeString(GENERATED.resolve(testClass + ".java"), code, StandardCharsets.UTF_8);
        Path copy = OUTPUT.resolve("yeni-testler");
        Files.createDirectories(copy.resolve("prompts").resolve(testClass));
        Files.writeString(copy.resolve(testClass + ".java"), code, StandardCharsets.UTF_8);
        Path promptFolder = PROMPTS.resolve(testClass);
        Files.createDirectories(promptFolder);
        for (JsonNode test : tests) {
            String method = test.path("metot").asText().replaceAll("[^A-Za-z0-9_]", "");
            if (method.isEmpty() || !code.contains(" " + method + "(")) {
                continue;
            }
            String prompt = testPrompt(testClass, method, test, target, requirements);
            Files.writeString(promptFolder.resolve(method + ".prompt.md"), prompt, StandardCharsets.UTF_8);
            Files.writeString(copy.resolve("prompts").resolve(testClass).resolve(method + ".prompt.md"), prompt, StandardCharsets.UTF_8);
        }
    }

    private static String testPrompt(String testClass, String method, JsonNode test, CoverageReport.ClassGap target,
                                     Map<String, String[]> requirements) {
        String code = test.path("gereksinim").asText().strip();
        String display = test.path("displayName").asText();
        String[] requirement = requirements.get(code);
        String pkg = target.className().split("\\.")[2];
        String module = MODULES.getOrDefault(pkg, "");
        StringBuilder text = new StringBuilder();
        text.append("---\ndescription: \"").append(requirement == null ? "AI" : code + ", AI").append(" · ")
                .append(display.replace("\"", "'")).append("\"\n---\n\n");
        text.append("# ").append(testClass).append(" · ").append(method).append("\n\n");
        text.append("## Rol\n\nSen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.\n\n");
        text.append("## Görev\n\n`").append(testClass).append("` sınıfına `").append(method)
                .append("` adlı test metodunu yaz. Test şunu doğrular: **").append(display).append("**\n\n");
        text.append("## Bağlam\n\n");
        if (requirement != null) {
            text.append("- **").append(code).append(" · ").append(requirement[0]).append(":** ")
                    .append(requirement[1].isEmpty() ? requirement[0] : requirement[1]).append('\n');
        }
        if (!module.isEmpty()) {
            text.append("- Modül belgesi: [docs/modules/").append(module).append(".md](../../../docs/modules/").append(module).append(".md)\n");
        }
        text.append("- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)\n");
        text.append("- Test edilen: `").append(target.className()).append("` (`").append(target.sourcePath()).append("`)\n");
        text.append("- Kapsanmayan metotlar (JaCoCo):\n");
        target.methods().forEach(gap -> text.append("  - ").append(gap.describe()).append('\n'));
        text.append("- Test dosyası: `src/test/java/com/eventify/ai/generated/").append(testClass).append(".java`\n\n");
        text.append("## Senaryo\n\n- **Given** ").append(test.path("given").asText())
                .append("\n- **When** ").append(test.path("when").asText()).append("\n- **Then**\n");
        test.path("then").forEach(item -> text.append("  - ").append(item.asText()).append('\n'));
        text.append("\n## Kurallar\n\n- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag(\"AI\")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.\n")
                .append("- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.\n")
                .append("- Metoda `@DisplayName(\"").append(display).append("\")`")
                .append(requirement == null ? "" : " ve `@Tag(\"" + code + "\")`").append(" eklenir.\n\n");
        text.append("## Kaçınılacaklar\n\n- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.\n")
                .append("- Tip listesinde olmayan yapıcı ya da metot uydurmak.\n\n");
        text.append("## Çıktı\n\n`").append(testClass).append("` sınıfında tek bir `").append(method).append("` metodu.\n\n");
        text.append("## Kabul kriterleri\n\n- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.\n")
                .append("- [ ] `./mvnw test -Dtest=").append(testClass).append('#').append(method).append("` ile geçer.\n")
                .append("- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.\n");
        return text.toString();
    }

    private static String reportText(CoverageReport report, List<Outcome> outcomes, String model, int requests, long millis) {
        StringBuilder text = new StringBuilder("# AI Kapsam Ajanı Raporu\n\n| | |\n|---|---|\n");
        long accepted = outcomes.stream().filter(Outcome::accepted).count();
        text.append("| Tarih | ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))).append(" |\n")
                .append("| Model | `").append(model).append("` |\n")
                .append("| LLM isteği | ").append(requests).append(" |\n")
                .append("| Süre | ").append(millis / 1000).append(" sn |\n")
                .append(String.format("| JaCoCo kapsamı | satır %%%.1f, dal %%%.1f |%n", report.linePercent(), report.branchPercent()))
                .append("| Eklenen test sınıfı | ").append(accepted).append(" / ").append(outcomes.size()).append(" |\n\n");

        text.append("## 1. Seçilen hedefler\n\nLLM'e sınıfın tamamı gönderilmez; yalnızca JaCoCo'da kırmızı (`✗`) satırı olan metotlar (içindeki sarı `◐` satırlarla birlikte), ")
                .append("sınıf başlığı ve bu kodda geçen tiplerin imzaları gönderilir.\n\n")
                .append("| Hedef sınıf | Test sınıfı | Sonuç | Test | Deneme | Gönderilen kod | Prompt | Not |\n|---|---|---|---|---|---|---|---|\n");
        for (Outcome outcome : outcomes) {
            text.append("| `").append(outcome.target().simpleName()).append("` | `").append(outcome.testClass()).append("` | ")
                    .append(outcome.accepted() ? "✅ eklendi" : "⚠️ yazılamadı").append(" | ").append(outcome.tests())
                    .append(" | ").append(outcome.attempts()).append(" | ").append(outcome.sentLines()).append(" / ")
                    .append(outcome.sourceLines()).append(" satır | ").append(outcome.promptChars()).append(" karakter | ")
                    .append(cell(outcome.note())).append(" |\n");
        }
        text.append("\nEklenen testler `src/test/java/com/eventify/ai/generated/` klasörüne, her test metodunun prompt'u `.github/prompts/<TestSınıfı>/` klasörüne yazıldı. ")
                .append("Sonraki pipeline'ın Unit Test aşamasında diğer birim testleriyle birlikte çalışırlar.\n\n");

        text.append("## 2. Kapsanmayan kod (eksikler)\n\nJaCoCo raporunda kırmızı satırı (hiçbir testin çalıştırmadığı satır) olan metotlar, en çok kırmızı satırı olan sınıftan başlayarak:\n\n")
                .append("| Sınıf | Çalışmayan satır | Denenmeyen dal | Metotlar |\n|---|---|---|---|\n");
        for (CoverageReport.ClassGap gap : report.gaps().stream().limit(25).toList()) {
            text.append("| `").append(gap.simpleName()).append("` | ").append(gap.missedLines()).append(" | ")
                    .append(gap.missedBranches()).append(" | ")
                    .append(gap.methods().stream().map(method -> method.name() + " (" + method.missedLines() + "/" + method.totalLines()
                            + " satır, " + method.missedBranches() + "/" + method.totalBranches() + " dal)")
                            .collect(Collectors.joining(", "))).append(" |\n");
        }
        if (report.gaps().size() > 25) {
            text.append("\nListede ").append(report.gaps().size() - 25).append(" sınıf daha var.\n");
        }
        return text.toString();
    }

    private static Map<String, String[]> requirements(String doc) {
        Map<String, String[]> rows = new LinkedHashMap<>();
        Matcher matcher = REQUIREMENT_ROW.matcher(doc.replace("\r\n", "\n"));
        while (matcher.find()) {
            rows.put(matcher.group(1), new String[]{matcher.group(2).strip(), matcher.group(3) == null ? "" : matcher.group(3).strip()});
        }
        return rows;
    }

    private static String firstLine(String text) {
        List<String> lines = text.lines().filter(value -> !value.isBlank()).toList();
        if (lines.isEmpty()) {
            return "";
        }
        String line = lines.get(0).endsWith(":") && lines.size() > 1 ? lines.get(0) + " " + lines.get(1) : lines.get(0);
        return line.length() > 200 ? line.substring(0, 200) + " …" : line;
    }

    private static String cell(String value) {
        return value.replace("|", "\\|").replace("\n", " ");
    }
}
