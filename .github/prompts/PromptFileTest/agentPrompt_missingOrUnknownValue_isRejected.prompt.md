---
description: "Gereksinim dışı · Eksik ya da dosyada olmayan yer tutucu değeri verilirse prompt oluşturulmaz"
---

# PromptFileTest · agentPrompt_missingOrUnknownValue_isRejected

## Rol

Sen yardımcı sınıfları gerçek dosyalarla, taklit nesne kullanmadan test eden bir test mühendisisin.

## Görev

`PromptFileTest` sınıfına `agentPrompt_missingOrUnknownValue_isRejected` adlı test metodunu yaz. Test şunu doğrular: **Eksik ya da dosyada olmayan yer tutucu değeri verilirse prompt oluşturulmaz**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/16-ai-test-agent.md](../../../docs/prompts/16-ai-test-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.PromptFile`
- Test dosyası: `src/test/java/com/eventify/ai/PromptFileTest.java`
- Sınıftaki hazırlık: Sınıf `docs/prompts/ai-agent` klasöründeki gerçek prompt dosyalarını okur; taklit nesne yoktur.

## Senaryo

- **Given** `failure-analysis` dosyasında yalnızca `basarisizTestler` yer tutucusu var
- **When** önce hiç değer verilmeden, sonra fazladan `fazla` değeriyle doldurulmak istenir
- **Then**
  - iki çağrıda da `IllegalStateException` fırlatılır

## Kurallar

- Taklit nesne kullanılmaz; sınıf projedeki gerçek prompt dosyalarını okur.
- Sınır durumlar (eksik ya da fazla değer) `assertThrows` ile doğrulanır.
- Sonuç metni yalnızca senaryoda geçen özellikleriyle doğrulanır; dosyanın tamamı karşılaştırılmaz.
- Metoda `@DisplayName("Eksik ya da dosyada olmayan yer tutucu değeri verilirse prompt oluşturulmaz")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Dosya yolunu test içinde elle birleştirmek; yol `PromptFile` sınıfındadır.
- Prompt metninin tamamını teste kopyalamak.
- Dosya içeriğini test sırasında değiştirmek.
- Kodda yorum satırı.

## Çıktı

`PromptFileTest` sınıfına eklenecek tek bir `agentPrompt_missingOrUnknownValue_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=PromptFileTest#agentPrompt_missingOrUnknownValue_isRejected` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
