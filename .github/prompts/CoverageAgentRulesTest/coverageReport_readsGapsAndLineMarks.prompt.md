---
description: "Gereksinim dışı · JaCoCo raporundan kapsanmayan metotlar ve satır işaretleri okunur, basit erişim metotları hedef alınmaz"
---

# CoverageAgentRulesTest · coverageReport_readsGapsAndLineMarks

## Rol

Sen yardımcı sınıfları gerçek dosyalarla, taklit nesne kullanmadan test eden bir test mühendisisin.

## Görev

`CoverageAgentRulesTest` sınıfına `coverageReport_readsGapsAndLineMarks` adlı test metodunu yaz. Test şunu doğrular: **JaCoCo raporundan kapsanmayan metotlar ve satır işaretleri okunur, basit erişim metotları hedef alınmaz**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/13-ai-coverage-agent.md](../../../docs/prompts/13-ai-coverage-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.CoverageReport, GapCode ve AiCoverageAgent.clean / rules`
- Test dosyası: `src/test/java/com/eventify/ai/CoverageAgentRulesTest.java`
- Sınıftaki hazırlık: Taklit nesne yoktur. JaCoCo raporu `@TempDir` içine yazılan küçük bir XML örneğidir.

## Senaryo

- **Given** TicketService için bir metodu kısmen, bir lambdası hiç, bir get metodu hiç, bir metodu tamamen çalışmış küçük bir JaCoCo XML raporu (dış DTD bildirimiyle)
- **When** `CoverageReport.read(xml)` çağrılır
- **Then**
  - tek hedef sınıf `com.eventify.ticket.TicketService` olur; get metodu ve kırmızı satırı olmayan metot hedef alınmaz
  - lambda ait olduğu `cancel` metoduna eklenir, eksik satır 3 olur
  - 11. satır `✗`, 12. satır `◐` işaretlenir
  - dal kapsamı 75.0 olur

## Kurallar

- Taklit nesne kullanılmaz; sınıf projedeki gerçek prompt dosyalarını okur.
- Sınır durumlar (eksik ya da fazla değer) `assertThrows` ile doğrulanır.
- Sonuç metni yalnızca senaryoda geçen özellikleriyle doğrulanır; dosyanın tamamı karşılaştırılmaz.
- Metoda `@DisplayName("JaCoCo raporundan kapsanmayan metotlar ve satır işaretleri okunur, basit erişim metotları hedef alınmaz")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Dosya yolunu test içinde elle birleştirmek; yol `PromptFile` sınıfındadır.
- Prompt metninin tamamını teste kopyalamak.
- Dosya içeriğini test sırasında değiştirmek.
- Kodda yorum satırı.

## Çıktı

`CoverageAgentRulesTest` sınıfına eklenecek tek bir `coverageReport_readsGapsAndLineMarks` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=CoverageAgentRulesTest#coverageReport_readsGapsAndLineMarks` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
