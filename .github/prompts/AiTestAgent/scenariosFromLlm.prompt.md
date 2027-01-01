---
description: "Gereksinim dışı · LLM senaryosu"
---

# AiTestAgent · scenariosFromLlm

## Rol

Sen LLM tabanlı test ajanları geliştiren ve modelin kararlarını kanıtla doğrulatan bir test mühendisisin.

## Görev

`AiTestAgent` sınıfına `scenariosFromLlm` adlı dinamik test fabrikasını (`@TestFactory`) yaz. Test şunu doğrular: **LLM senaryosu**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/16-ai-test-agent.md](../../../docs/prompts/16-ai-test-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.AiTestAgent`
- Test dosyası: `src/test/java/com/eventify/ai/AiTestAgent.java`
- Sınıftaki hazırlık: `@SpringBootTest(webEnvironment = RANDOM_PORT)` ve H2 ile uygulama açılır. `LLM_API_KEY` `.env` dosyasından ya da ortam değişkeninden okunur. Prompt'lar `docs/prompts/ai-agent` klasöründen gelir.

## Senaryo

- **Given** uygulama H2 ile açık; ajan kendi test verisini (6 rol, etkinlikler, satılmış ve ayrılmış koltuklar, kuponlar, yorum, takip, bildirim) kurmuş ve anlık görüntüsünü almış
- **When** ajan izlenebilirlik matrisini çıkarır, `coverage-analysis` ve `scenario-generation` prompt'larını gönderir, her senaryoyu anlık görüntüyü geri yükleyip rolle giriş yaparak HTTP isteği olarak çalıştırır, farklı çıkanları `scenario-review` ve gerekirse `bug-recheck` ile değerlendirtir
- **Then**
  - her gereksinim için bir kapsam testi ve her senaryo için bir dinamik test üretilir (testi olmayan gereksinimin kapsam testi atlanır)
  - kritik senaryoda kanıtlanmış uygulama hatası varsa ilgili dinamik test başarısız olur
  - `ai-test-raporu.md` ve `llm-kayitlari.md` her durumda yazılır
  - anahtar yoksa test atlanır; `-Dai.required=true` ile anahtarsız çalışma başarısız olur

## Kurallar

- Ajan LLM anahtarı yoksa `assumeTrue` ile atlanır; `-Dai.required=true` verilirse anahtarsızlık hata sayılır.
- LLM'e giden bütün metinler `docs/prompts/ai-agent` altındaki dosyalardan `PromptFile.fill` ile üretilir.
- Her LLM isteği ve cevabı `LlmLog` ile kaydedilir; kayıt dosyası hata durumunda da yazılır.
- LLM kararı kanıtla (adres satırı, belgeden birebir cümle) doğrulanmadan uygulama hatası sayılmaz.
- Metoda `@DisplayName("LLM senaryosu")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Prompt metnini Java koduna gömmek.
- Anahtarı koda, loga ya da rapora yazmak.
- Senaryoların birbirinin verisini değiştirmesine izin vermek.
- Kodda yorum satırı.

## Çıktı

`AiTestAgent` sınıfına eklenecek tek bir `scenariosFromLlm` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true -Dit.test=AiTestAgent` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
