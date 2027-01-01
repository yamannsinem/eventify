---
description: "Gereksinim dışı · Başarısız testlerin raporlarını LLM'e analiz ettirir"
---

# AiLogAnalyzer · analyzeFailedTests

## Rol

Sen LLM tabanlı test ajanları geliştiren ve modelin kararlarını kanıtla doğrulatan bir test mühendisisin.

## Görev

`AiLogAnalyzer` sınıfına `analyzeFailedTests` adlı test metodunu yaz. Test şunu doğrular: **Başarısız testlerin raporlarını LLM'e analiz ettirir**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/12-ai-test-agent.md](../../../docs/prompts/12-ai-test-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.AiLogAnalyzer`
- Test dosyası: `src/test/java/com/eventify/ai/AiLogAnalyzer.java`
- Sınıftaki hazırlık: Uygulama açılmaz; `target/surefire-reports` ve `target/failsafe-reports` altındaki XML raporları okunur. Prompt `docs/prompts/ai-agent/failure-analysis.md` dosyasından gelir.

## Senaryo

- **Given** pipeline başarısız olmuş; `LLM_API_KEY` tanımlı
- **When** analizci başarısız test raporlarını toplar ve `failure-analysis` prompt'unu gönderir
- **Then**
  - başarısız test yoksa hatanın derleme ya da deploy aşamasında olabileceğini yazar
  - varsa her test için olası neden, düzeltme önerisi ve bakılacak dosyayı `hata-analizi.md` dosyasına yazar
  - LLM kaydını `hata-analizi-llm.md` dosyasına yazar
  - anahtar yoksa test atlanır

## Kurallar

- Ajan LLM anahtarı yoksa `assumeTrue` ile atlanır; `-Dai.required=true` verilirse anahtarsızlık hata sayılır.
- LLM'e giden bütün metinler `docs/prompts/ai-agent` altındaki dosyalardan `PromptFile.fill` ile üretilir.
- Her LLM isteği ve cevabı `LlmLog` ile kaydedilir; kayıt dosyası hata durumunda da yazılır.
- LLM kararı kanıtla (adres satırı, belgeden birebir cümle) doğrulanmadan uygulama hatası sayılmaz.
- Metoda `@DisplayName("Başarısız testlerin raporlarını LLM'e analiz ettirir")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Prompt metnini Java koduna gömmek.
- Anahtarı koda, loga ya da rapora yazmak.
- Senaryoların birbirinin verisini değiştirmesine izin vermek.
- Kodda yorum satırı.

## Çıktı

`AiLogAnalyzer` sınıfına eklenecek tek bir `analyzeFailedTests` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true -Dit.test=AiLogAnalyzer` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
