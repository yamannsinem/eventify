package com.eventify.ai;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoverageAgentRulesTest {

    @Test
    @DisplayName("JaCoCo raporundan kapsanmayan metotlar ve satır işaretleri okunur, basit erişim metotları hedef alınmaz")
    void coverageReport_readsGapsAndLineMarks(@TempDir Path folder) throws Exception {
        Path xml = folder.resolve("jacoco.xml");
        Files.writeString(xml, """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?><!DOCTYPE report PUBLIC "-//JACOCO//DTD Report 1.1//EN" "report.dtd">
                <report name="eventify">
                  <package name="com/eventify/ticket">
                    <class name="com/eventify/ticket/TicketService" sourcefilename="TicketService.java">
                      <method name="cancel" desc="()V" line="10"><counter type="LINE" missed="2" covered="6"/><counter type="BRANCH" missed="1" covered="3"/></method>
                      <method name="lambda$cancel$0" desc="()V" line="12"><counter type="LINE" missed="1" covered="0"/></method>
                      <method name="getClock" desc="()V" line="30"><counter type="LINE" missed="1" covered="0"/></method>
                      <method name="now" desc="()V" line="40"><counter type="LINE" missed="0" covered="1"/></method>
                    </class>
                    <sourcefile name="TicketService.java">
                      <line nr="11" mi="3" ci="0" mb="0" cb="0"/>
                      <line nr="12" mi="1" ci="4" mb="1" cb="1"/>
                    </sourcefile>
                  </package>
                  <counter type="LINE" missed="4" covered="7"/>
                  <counter type="BRANCH" missed="1" covered="3"/>
                </report>
                """, StandardCharsets.UTF_8);

        CoverageReport report = CoverageReport.read(xml);

        assertEquals(1, report.gaps().size());
        CoverageReport.ClassGap gap = report.gaps().get(0);
        assertEquals("com.eventify.ticket.TicketService", gap.className());
        assertEquals(1, gap.methods().size());
        assertEquals(3, gap.methods().get(0).missedLines());
        assertEquals("✗", gap.lineMarks().get(11));
        assertEquals("◐", gap.lineMarks().get(12));
        assertEquals(75.0, report.branchPercent());
    }

    @Test
    @DisplayName("LLM'in yazdığı test yorum satırlarından temizlenir, kurallara uymayan test reddedilir")
    void generatedTest_isCleanedAndChecked() {
        String code = AiCoverageAgent.clean("""
                package com.eventify.ai.generated;
                // açıklama
                class TicketServiceAiTest {
                    /* blok */
                    @Test void cancel() { new TicketService(null, null, null, null); } // satır sonu
                }
                """);

        assertFalse(code.contains("açıklama") || code.contains("blok") || code.contains("satır sonu"));
        assertEquals("", AiCoverageAgent.rules(code, "TicketServiceAiTest", "TicketService"));
        assertTrue(AiCoverageAgent.rules(code.replace("@Test", "@SpringBootTest"), "TicketServiceAiTest", "TicketService")
                .contains("@SpringBootTest"));
        assertTrue(AiCoverageAgent.rules(code, "EventServiceAiTest", "EventService").contains("Sınıf adı"));
    }

    @Test
    @DisplayName("LLM'e sınıfın tamamı değil, yalnızca kapsanmayan metot, sınıf başlığı ve sabitler gönderilir")
    void gapCode_sendsOnlyUncoveredMethods() {
        String source = """
                package com.eventify.ticket;

                @Service
                public class TicketService {

                    public static final int MAX_SEATS = 4;

                    private final TicketRepository repository;

                    public TicketService(TicketRepository repository) {
                        this.repository = repository;
                    }

                    public int count() {
                        return repository.findAll().size();
                    }

                    @Transactional
                    public void cancel(Long id) {
                        if (id == null) {
                            throw new TicketException("Bilet yok");
                        }
                        repository.deleteById(id);
                    }
                }
                """;
        CoverageReport.ClassGap gap = new CoverageReport.ClassGap("com.eventify.ticket.TicketService",
                "src/main/java/com/eventify/ticket/TicketService.java",
                List.of(new CoverageReport.MethodGap("cancel", 20, 2, 4, 1, 2)), Map.of(20, "◐", 21, "✗"));

        GapCode.Snippet snippet = GapCode.extract(source, gap);

        assertTrue(snippet.annotated().contains("  21 ✗             throw new TicketException(\"Bilet yok\");"));
        assertTrue(snippet.plain().contains("@Service") && snippet.plain().contains("MAX_SEATS = 4")
                && snippet.plain().contains("@Transactional"));
        assertFalse(snippet.plain().contains("count()") || snippet.plain().contains("this.repository = repository"));
        assertEquals(10, snippet.lineCount());
    }
}
