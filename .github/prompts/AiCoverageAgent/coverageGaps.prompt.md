---
description: "Gereksinim dışı · "
---

# AiCoverageAgent · coverageGaps

## Rol

Sen LLM tabanlı test ajanları geliştiren ve modelin kararlarını kanıtla doğrulatan bir test mühendisisin.

## Görev

`AiCoverageAgent` sınıfına `coverageGaps` adlı dinamik test fabrikasını (`@TestFactory`) yaz. Test şunu doğrular: ****

## Bağlam

- Geliştirme prompt'u: [docs/prompts/13-ai-coverage-agent.md](../../../docs/prompts/13-ai-coverage-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.AiCoverageAgent`
- Test dosyası: `src/test/java/com/eventify/ai/AiCoverageAgent.java`
- Sınıftaki hazırlık: Spring bağlamı açılmaz. `target/site/jacoco/jacoco.xml` Coverage aşamasında üretilmiş olmalıdır. `LLM_API_KEY` `.env` dosyasından ya da ortam değişkeninden okunur. Prompt'lar `docs/prompts/ai-agent/unit-test-generation.md` ve `unit-test-fix.md` dosyalarından gelir.

## Senaryo

- **Given** JaCoCo raporu var; `LLM_API_KEY` tanımlı
- **When** ajan en çok kırmızı satırı olan sınıfları seçer, her biri için yalnızca kırmızı satırlı metotları ve kullandıkları tiplerin imzalarını `unit-test-generation` prompt'uyla gönderir, gelen testi derleyip iki kez çalıştırır, gerekirse `unit-test-fix` ile en fazla iki kez düzelttirir
- **Then**
  - genel kapsamı gösteren bir dinamik test ve her hedef için bir dinamik test üretilir
  - kabul edilen test `src/test/java/com/eventify/ai/generated/` klasörüne, prompt'ları `.github/prompts/` klasörüne yazılır
  - yazılamayan hedefin dinamik testi atlanır (skipped), nedeni rapora yazılır
  - `kapsam-raporu.md` gönderilen kod satırı ve prompt boyutunu gösterir; `kapsam-llm-kayitlari.md` her durumda yazılır

## Kurallar

- Ajan LLM anahtarı yoksa `assumeTrue` ile atlanır; `-Dai.required=true` verilirse anahtarsızlık hata sayılır.
- LLM'e giden bütün metinler `docs/prompts/ai-agent` altındaki dosyalardan `PromptFile.fill` ile üretilir.
- Her LLM isteği ve cevabı `LlmLog` ile kaydedilir; kayıt dosyası hata durumunda da yazılır.
- LLM kararı kanıtla (adres satırı, belgeden birebir cümle) doğrulanmadan uygulama hatası sayılmaz.
- Metoda `@DisplayName("")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Prompt metnini Java koduna gömmek.
- Anahtarı koda, loga ya da rapora yazmak.
- Senaryoların birbirinin verisini değiştirmesine izin vermek.
- Kodda yorum satırı.

## Çıktı

`AiCoverageAgent` sınıfına eklenecek tek bir `coverageGaps` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true -Dit.test=AiCoverageAgent` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
