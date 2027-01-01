---
description: "Gereksinim dışı · LLM'e sınıfın tamamı değil, yalnızca kapsanmayan metot, sınıf başlığı ve sabitler gönderilir"
---

# CoverageAgentRulesTest · gapCode_sendsOnlyUncoveredMethods

## Rol

Sen yardımcı sınıfları gerçek dosyalarla, taklit nesne kullanmadan test eden bir test mühendisisin.

## Görev

`CoverageAgentRulesTest` sınıfına `gapCode_sendsOnlyUncoveredMethods` adlı test metodunu yaz. Test şunu doğrular: **LLM'e sınıfın tamamı değil, yalnızca kapsanmayan metot, sınıf başlığı ve sabitler gönderilir**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/13-ai-coverage-agent.md](../../../docs/prompts/13-ai-coverage-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.CoverageReport, GapCode ve AiCoverageAgent.clean / rules`
- Test dosyası: `src/test/java/com/eventify/ai/CoverageAgentRulesTest.java`
- Sınıftaki hazırlık: Taklit nesne yoktur. JaCoCo raporu `@TempDir` içine yazılan küçük bir XML örneğidir.

## Senaryo

- **Given** `@Service` anotasyonlu, bir sabiti, bir yapıcısı, tamamen çalışmış bir `count` metodu ve kırmızı satırı olan `@Transactional` bir `cancel` metodu bulunan küçük bir sınıf kaynağı; JaCoCo 20. satırı `◐`, 21. satırı `✗` işaretlemiş
- **When** `GapCode.extract(kaynak, hedef)` çağrılır
- **Then**
  - 21. satır numarası ve `✗` işaretiyle gönderilen koda girer
  - sınıf anotasyonu, sabit ve metodun `@Transactional` anotasyonu gönderilir
  - tamamen çalışmış `count` metodu ve yapıcının gövdesi gönderilmez
  - gönderilen kod 10 satırdır

## Kurallar

- Taklit nesne kullanılmaz; sınıf projedeki gerçek prompt dosyalarını okur.
- Sınır durumlar (eksik ya da fazla değer) `assertThrows` ile doğrulanır.
- Sonuç metni yalnızca senaryoda geçen özellikleriyle doğrulanır; dosyanın tamamı karşılaştırılmaz.
- Metoda `@DisplayName("LLM'e sınıfın tamamı değil, yalnızca kapsanmayan metot, sınıf başlığı ve sabitler gönderilir")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Dosya yolunu test içinde elle birleştirmek; yol `PromptFile` sınıfındadır.
- Prompt metninin tamamını teste kopyalamak.
- Dosya içeriğini test sırasında değiştirmek.
- Kodda yorum satırı.

## Çıktı

`CoverageAgentRulesTest` sınıfına eklenecek tek bir `gapCode_sendsOnlyUncoveredMethods` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=CoverageAgentRulesTest#gapCode_sendsOnlyUncoveredMethods` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
