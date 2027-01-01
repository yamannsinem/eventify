---
description: "Gereksinim dışı · Sistem mesajı ön bilgi bölümü olmadan tek satır olarak okunur"
---

# PromptFileTest · systemMessage_isReadWithoutFrontMatter

## Rol

Sen yardımcı sınıfları gerçek dosyalarla, taklit nesne kullanmadan test eden bir test mühendisisin.

## Görev

`PromptFileTest` sınıfına `systemMessage_isReadWithoutFrontMatter` adlı test metodunu yaz. Test şunu doğrular: **Sistem mesajı ön bilgi bölümü olmadan tek satır olarak okunur**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/16-ai-test-agent.md](../../../docs/prompts/16-ai-test-agent.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ai.PromptFile`
- Test dosyası: `src/test/java/com/eventify/ai/PromptFileTest.java`
- Sınıftaki hazırlık: Sınıf `docs/prompts/ai-agent` klasöründeki gerçek prompt dosyalarını okur; taklit nesne yoktur.

## Senaryo

- **Given** `system-message.md` dosyası ön bilgi bölümüyle başlıyor
- **When** `PromptFile.read("system-message")` çağrılır
- **Then**
  - metin "Sen deneyimli bir yazılım test mühendisisin." ile başlar ve "JSON dışında hiçbir şey yazma." ile biter
  - metinde satır sonu yoktur

## Kurallar

- Taklit nesne kullanılmaz; sınıf projedeki gerçek prompt dosyalarını okur.
- Sınır durumlar (eksik ya da fazla değer) `assertThrows` ile doğrulanır.
- Sonuç metni yalnızca senaryoda geçen özellikleriyle doğrulanır; dosyanın tamamı karşılaştırılmaz.
- Metoda `@DisplayName("Sistem mesajı ön bilgi bölümü olmadan tek satır olarak okunur")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Dosya yolunu test içinde elle birleştirmek; yol `PromptFile` sınıfındadır.
- Prompt metninin tamamını teste kopyalamak.
- Dosya içeriğini test sırasında değiştirmek.
- Kodda yorum satırı.

## Çıktı

`PromptFileTest` sınıfına eklenecek tek bir `systemMessage_isReadWithoutFrontMatter` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=PromptFileTest#systemMessage_isReadWithoutFrontMatter` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
