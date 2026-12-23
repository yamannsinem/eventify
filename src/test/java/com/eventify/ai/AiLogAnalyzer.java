package com.eventify.ai;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

@DisplayName("AI hata analizi")
class AiLogAnalyzer {

    private static final Path OUTPUT = Path.of("target", "ai-agent");

    @Test
    @DisplayName("Başarısız testlerin raporlarını LLM'e analiz ettirir")
    void analyzeFailedTests() throws Exception {
        AgentConfig config = AgentConfig.load();
        assumeTrue(config.hasApiKey(), "LLM_API_KEY tanımlı olmadığı için hata analizi atlandı");

        List<String> failures = collectFailures();
        if (failures.isEmpty()) {
            write("# AI Hata Analizi\n\nTest raporlarında başarısız test bulunamadı. "
                    + "Hata derleme veya deploy aşamasında olabilir, Jenkins konsol çıktısına bakın.\n");
            return;
        }

        LlmLog log = new LlmLog();
        JsonNode analysis = new LlmClient(config, log).askJson("Hata analizi", prompt(failures));

        StringBuilder text = new StringBuilder("# AI Hata Analizi\n\n");
        text.append(analysis.path("ozet").asText()).append("\n\n");
        for (JsonNode item : analysis.path("hatalar")) {
            text.append("## ").append(item.path("test").asText()).append("\n\n");
            text.append("- **Olası neden:** ").append(item.path("neden").asText()).append("\n");
            text.append("- **Önerilen düzeltme:** ").append(item.path("oneri").asText()).append("\n");
            text.append("- **Bakılacak dosya:** ").append(item.path("dosya").asText()).append("\n\n");
        }
        write(text.toString());
        log.write(OUTPUT.resolve("hata-analizi-llm.md"), config.model());
    }

    private String prompt(List<String> failures) {
        return """
                eventify adlı Java 21, Spring Boot 3 projesinin Jenkins pipeline'ında aşağıdaki testler başarısız oldu.
                Paketler: com.eventify.user (kullanıcı), com.eventify.event (etkinlik), com.eventify.ticket (bilet), com.eventify.contact (iletişim), com.eventify.follow (takip ve bildirim).
                Testler: unit (JUnit 5, Mockito), entegrasyon (MockMvc, H2), uçtan uca (Selenium).

                Her başarısız test için olası nedeni ve düzeltme önerisini yaz.
                Cevabın şu JSON biçiminde olsun:
                {"ozet":"genel durum 1-2 cümle","hatalar":[{"test":"sınıf ve test adı","neden":"olası neden","oneri":"nasıl düzeltilir","dosya":"bakılması gereken dosya"}]}

                ## Başarısız test raporları
                %s
                """.formatted(String.join("\n\n", failures));
    }

    private List<String> collectFailures() throws IOException {
        List<String> failures = new ArrayList<>();
        for (Path folder : List.of(Path.of("target", "surefire-reports"), Path.of("target", "failsafe-reports"))) {
            if (!Files.isDirectory(folder)) {
                continue;
            }
            try (Stream<Path> files = Files.list(folder)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".txt")).sorted().toList()) {
                    String content = Files.readString(file, StandardCharsets.UTF_8);
                    if ((content.contains("FAILURE!") || content.contains("ERROR!")) && failures.size() < 4) {
                        failures.add(content.length() > 2000 ? content.substring(0, 2000) : content);
                    }
                }
            }
        }
        return failures;
    }

    private void write(String text) throws IOException {
        Files.createDirectories(OUTPUT);
        Files.writeString(OUTPUT.resolve("hata-analizi.md"), text, StandardCharsets.UTF_8);
    }
}
