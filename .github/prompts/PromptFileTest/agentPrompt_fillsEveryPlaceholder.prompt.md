---
description: "Gereksinim dışı · Ajanın prompt dosyaları okunur ve bütün yer tutucuları doldurulur"
---

# PromptFileTest · agentPrompt_fillsEveryPlaceholder

## Rol

Sen yardımcı sınıfları gerçek dosyalarla, taklit nesne kullanmadan test eden bir test mühendisisin.

## Görev

`PromptFileTest` sınıfına `agentPrompt_fillsEveryPlaceholder` adlı parametreli test metodunu yaz. Test şunu doğrular: **Ajanın prompt dosyaları okunur ve bütün yer tutucuları doldurulur**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/12-ai-test-agent.md](../../../docs/prompts/12-ai-test-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.PromptFile`
- Test dosyası: `src/test/java/com/eventify/ai/PromptFileTest.java`
- Sınıftaki hazırlık: Sınıf `docs/prompts/ai-agent` klasöründeki gerçek prompt dosyalarını okur; taklit nesne yoktur.

## Senaryo

- **Given** parametredeki prompt dosyası ve yer tutucu adları; her ad için `<ad değeri>` metni
- **When** `PromptFile.fill(dosya, değerler)` çağrılır
- **Then**
  - sonuçta `{{` kalmaz ve ön bilgideki `description:` satırı yoktur
  - metin `## Görev` ile başlar
  - her değer metinde geçer

## Test verisi

```java
@CsvSource(delimiter = '|', value = {
        "coverage-analysis     | testiOlmayanlar,gereksinimler,matris",
        "scenario-generation   | senaryoSayisi,oncelikliGereksinimler,gereksinimBelgesi,testVerisi",
        "scenario-review       | senaryolar,adresler,testVerisi",
        "bug-recheck           | senaryolar,gereksinimBelgesi,testVerisi",
        "failure-analysis      | basarisizTestler",
        "unit-test-generation  | hedefSinif,hedefBasit,testSinifi,eksikMetotlar,gereksinimler,kaynakYolu,eksikKod,tipler",
        "unit-test-fix         | hedefSinif,testSinifi,hatalar,kod,kaynakYolu,eksikKod,tipler"
})
```

## Kurallar

- Taklit nesne kullanılmaz; sınıf projedeki gerçek prompt dosyalarını okur.
- Sınır durumlar (eksik ya da fazla değer) `assertThrows` ile doğrulanır.
- Sonuç metni yalnızca senaryoda geçen özellikleriyle doğrulanır; dosyanın tamamı karşılaştırılmaz.
- Metoda `@DisplayName("Ajanın prompt dosyaları okunur ve bütün yer tutucuları doldurulur")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Dosya yolunu test içinde elle birleştirmek; yol `PromptFile` sınıfındadır.
- Prompt metninin tamamını teste kopyalamak.
- Dosya içeriğini test sırasında değiştirmek.
- Kodda yorum satırı.

## Çıktı

`PromptFileTest` sınıfına eklenecek tek bir `agentPrompt_fillsEveryPlaceholder` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=PromptFileTest#agentPrompt_fillsEveryPlaceholder` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
