---
description: "Gereksinim dışı · LLM'in yazdığı test yorum satırlarından temizlenir, kurallara uymayan test reddedilir"
---

# CoverageAgentRulesTest · generatedTest_isCleanedAndChecked

## Rol

Sen yardımcı sınıfları gerçek dosyalarla, taklit nesne kullanmadan test eden bir test mühendisisin.

## Görev

`CoverageAgentRulesTest` sınıfına `generatedTest_isCleanedAndChecked` adlı test metodunu yaz. Test şunu doğrular: **LLM'in yazdığı test yorum satırlarından temizlenir, kurallara uymayan test reddedilir**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/13-ai-coverage-agent.md](../../../docs/prompts/13-ai-coverage-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.CoverageReport, GapCode ve AiCoverageAgent.clean / rules`
- Test dosyası: `src/test/java/com/eventify/ai/CoverageAgentRulesTest.java`
- Sınıftaki hazırlık: Taklit nesne yoktur. JaCoCo raporu `@TempDir` içine yazılan küçük bir XML örneğidir.

## Senaryo

- **Given** satır, blok ve satır sonu yorumları içeren bir AI test kodu
- **When** kod `AiCoverageAgent.clean` ile temizlenir ve `AiCoverageAgent.rules` ile kontrol edilir
- **Then**
  - yorumların hiçbiri kalmaz
  - kurallara uyan kodda sorun listesi boş olur
  - `@SpringBootTest` içeren ve sınıf adı farklı olan kod için ilgili sorunlar yazılır

## Kurallar

- Taklit nesne kullanılmaz; sınıf projedeki gerçek prompt dosyalarını okur.
- Sınır durumlar (eksik ya da fazla değer) `assertThrows` ile doğrulanır.
- Sonuç metni yalnızca senaryoda geçen özellikleriyle doğrulanır; dosyanın tamamı karşılaştırılmaz.
- Metoda `@DisplayName("LLM'in yazdığı test yorum satırlarından temizlenir, kurallara uymayan test reddedilir")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Dosya yolunu test içinde elle birleştirmek; yol `PromptFile` sınıfındadır.
- Prompt metninin tamamını teste kopyalamak.
- Dosya içeriğini test sırasında değiştirmek.
- Kodda yorum satırı.

## Çıktı

`CoverageAgentRulesTest` sınıfına eklenecek tek bir `generatedTest_isCleanedAndChecked` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=CoverageAgentRulesTest#generatedTest_isCleanedAndChecked` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
