---
description: "D-01 · Ziyaretçi footer'dan iletişim formuna gider, mesajı admin panelinde görünür"
---

# SupportJourneyE2E · visitorMessage_appearsInAdminPanel

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`SupportJourneyE2E` sınıfına `visitorMessage_appearsInAdminPanel` adlı test metodunu yaz. Test şunu doğrular: **Ziyaretçi footer'dan iletişim formuna gider, mesajı admin panelinde görünür**

## Bağlam

- **D-01 · İletişim formu:** Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Gönderilince form yerine "Mesajın iletildi" onay paneli çıkar. Admin mesajları okur ve okundu olarak işaretler.
- Modül belgesi: [docs/modules/contact-support.md](../../../docs/modules/contact-support.md)
- Geliştirme prompt'u: [docs/prompts/08-contact-support.md](../../../docs/prompts/08-contact-support.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Footer, İletişim, Destek ve 404 sayfaları`
- Test dosyası: `src/test/java/com/eventify/e2e/SupportJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** giriş yapmamış ziyaretçi ve sonradan oluşturulan Demo Admin
- **When** ziyaretçi footer'dan İletişim formuna gider, mesaj gönderir, "Yeni mesaj gönder"e tıklar; admin giriş yapıp Mesajlar sayfasını açar
- **Then**
  - form yerine "Mesajın iletildi" paneli görünür ve Gönder butonu kaybolur
  - "Yeni mesaj gönder" formu geri getirir
  - admin sayfasında "Bilet iadesi" mesajı görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Ziyaretçi footer'dan iletişim formuna gider, mesajı admin panelinde görünür")` ve `@Tag("D-01")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`SupportJourneyE2E` sınıfına eklenecek tek bir `visitorMessage_appearsInAdminPanel` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=SupportJourneyE2E#visitorMessage_appearsInAdminPanel'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
