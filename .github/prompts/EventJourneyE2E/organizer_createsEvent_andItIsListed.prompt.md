---
description: "F-08 · Organizatör panelden yeni etkinlik oluşturur, etkinlik sitede listelenir"
---

# EventJourneyE2E · organizer_createsEvent_andItIsListed

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`EventJourneyE2E` sınıfına `organizer_createsEvent_andItIsListed` adlı test metodunu yaz. Test şunu doğrular: **Organizatör panelden yeni etkinlik oluşturur, etkinlik sitede listelenir**

## Bağlam

- **F-08 · Etkinlik yönetimi:** Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. İsteğe bağlı olarak ön sıralar (1. kategori) ve orta sıralar (2. kategori) için ayrı fiyat girilebilir. Bileti satılmış etkinlik silinemez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Ana sayfa araması, etkinlik detayı ve organizatörün etkinlik formu`
- Test dosyası: `src/test/java/com/eventify/e2e/EventJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** organizatör Ayşe, "Konser" kategorisi, "Deniz Aksoy" sanatçısı ve İzmir'de "Liman Sahnesi" var
- **When** Ayşe menüden Organizatör paneli → Etkinlikler → Yeni etkinlik yolunu izler, 10 gün sonrası 20:00 için 250 TL'lik "Selenium Gecesi" formunu doldurup kaydeder, sonra sitede "selenium" arar
- **Then**
  - başarı mesajında "Selenium Gecesi" geçer
  - aramada 1 sonuç çıkar ve sonuçta "Liman Sahnesi" görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Organizatör panelden yeni etkinlik oluşturur, etkinlik sitede listelenir")` ve `@Tag("F-08")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`EventJourneyE2E` sınıfına eklenecek tek bir `organizer_createsEvent_andItIsListed` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventJourneyE2E#organizer_createsEvent_andItIsListed'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
