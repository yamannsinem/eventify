---
description: Adım 12 · Gereksinimlerden senaryo üreten, çalıştıran ve sonucu değerlendiren AI test ajanı
---

# 12 · AI test ajanı

## Rol

Sen LLM tabanlı test otomasyonu geliştiren, modelin yanılabileceğini hesaba katıp her kararını kanıtla doğrulatan bir test mühendisisin.

## Görev

Gereksinim belgesini ve testlerdeki `@Tag` etiketlerini okuyup eksik ve zayıf gereksinimleri bulan, LLM'e HTTP test senaryoları ürettiren, bunları kontrollü bir ortamda çalışan uygulamaya gönderen, farklı çıkan sonuçları LLM'e kanıtla değerlendirten ve sonuçları raporlayan bir JUnit `@TestFactory` ajanı yaz.

## Bağlam

- [09-ai-test-agent.md](../09-ai-test-agent.md): adımlar, dayanıklılık, çıktılar
- [02-functional-requirements.md](../02-functional-requirements.md): gereksinimler ve adres tablosu (ajanın tek bilgi kaynağı)
- Ajanın prompt'ları: [ai-agent/](ai-agent) klasörü

## Kurallar

- Prompt metinleri Java kodunda durmaz; `PromptFile.fill(ad, değerler)` `docs/prompts/ai-agent/<ad>.md` dosyasını okur, ön bilgi bölümünü atar, `{{yerTutucu}}` alanlarını doldurur. Eksik ya da fazla değer hata verir.
- `TraceabilityMatrix` testlerdeki `@Tag` değerlerinden gereksinim → test eşlemesini çıkarır; testi olmayan gereksinim LLM'e sorulmadan Eksik sayılır.
- Ajan `@SpringBootTest(webEnvironment = RANDOM_PORT)` ile uygulamayı H2 üzerinde açar, kendi test verisini kurar, anlık görüntüsünü alır ve her senaryodan önce geri yükler.
- Her senaryo tek HTTP isteğidir; `AppClient` rolle giriş yapar, CSRF anahtarını ekler ya da bilerek eklemez.
- Değerlendirme adımında isteğin adres tablosu satırını `AddressTable` bulur ve LLM'e verir; ikinci kontrolde LLM'in alıntıladığı cümle belgede birebir aranır ve gerçek durum kodunu içermelidir.
- `LlmClient` cevap payını dakikalık token sınırına göre hesaplar; 429, 5xx, bozuk JSON ve bağlantı kopmasında bekleyip yeniden dener. Bütün istek ve cevaplar `LlmLog` ile `llm-kayitlari.md` dosyasına yazılır.
- Kritik senaryoda uygulama hatası kalırsa test başarısız olur ve deploy durur. Anahtar yoksa ajan atlanır; Jenkins'te `-Dai.required=true` ile anahtarsız çalışma hata sayılır.

## Kaçınılacaklar

- LLM'in kararını kanıtsız kabul etmek.
- Senaryoların birbirinin verisini değiştirmesine izin vermek.
- Anahtarı koda, loga ya da rapora yazmak.

## Çıktı

`ai` paketi: `AiTestAgent`, `AiLogAnalyzer`, `AgentConfig`, `LlmClient`, `LlmLog`, `PromptFile`, `TraceabilityMatrix`, `AddressTable`, `AppClient`, `Scenario`, `ScenarioRun`, `AgentReport`; `docs/prompts/ai-agent/*.md`.

## Kabul kriterleri

- [ ] `PromptFileTest` geçer: her prompt dosyası bütün yer tutucularıyla okunur.
- [ ] Ajan Jenkins'te çalışır, senaryolar test sonuçlarında tek tek görünür, `ai-test-raporu.md` ve `llm-kayitlari.md` build'e eklenir.
- [ ] Bilerek yanlış beklenti verilen senaryo "beklenti hatalı" olarak sınıflandırılır, uygulama hatası sayılmaz.
