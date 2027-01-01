package com.eventify.ai;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptFileTest {

    @ParameterizedTest(name = "{0}.md")
    @DisplayName("Ajanın prompt dosyaları okunur ve bütün yer tutucuları doldurulur")
    @CsvSource(delimiter = '|', value = {
            "coverage-analysis     | testiOlmayanlar,gereksinimler,matris",
            "scenario-generation   | senaryoSayisi,oncelikliGereksinimler,gereksinimBelgesi,testVerisi",
            "scenario-review       | senaryolar,adresler,testVerisi",
            "bug-recheck           | senaryolar,gereksinimBelgesi,testVerisi",
            "failure-analysis      | basarisizTestler"
    })
    void agentPrompt_fillsEveryPlaceholder(String name, String keys) {
        Map<String, String> values = new LinkedHashMap<>();
        Arrays.stream(keys.split(",")).forEach(key -> values.put(key, "<" + key + " değeri>"));
        String prompt = PromptFile.fill(name, values);
        assertFalse(prompt.contains("{{"));
        assertFalse(prompt.contains("description:"));
        assertTrue(prompt.startsWith("## Görev"));
        values.values().forEach(value -> assertTrue(prompt.contains(value), value));
    }

    @Test
    @DisplayName("Eksik ya da dosyada olmayan yer tutucu değeri verilirse prompt oluşturulmaz")
    void agentPrompt_missingOrUnknownValue_isRejected() {
        assertThrows(IllegalStateException.class, () -> PromptFile.fill("failure-analysis", Map.of()));
        assertThrows(IllegalStateException.class,
                () -> PromptFile.fill("failure-analysis", Map.of("basarisizTestler", "rapor", "fazla", "değer")));
    }

    @Test
    @DisplayName("Sistem mesajı ön bilgi bölümü olmadan tek satır olarak okunur")
    void systemMessage_isReadWithoutFrontMatter() {
        String system = PromptFile.read("system-message");
        assertTrue(system.startsWith("Sen deneyimli bir yazılım test mühendisisin."));
        assertTrue(system.endsWith("JSON dışında hiçbir şey yazma."));
        assertFalse(system.contains("\n"));
    }
}
