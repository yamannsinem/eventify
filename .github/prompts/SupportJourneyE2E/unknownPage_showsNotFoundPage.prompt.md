---
description: "Gereksinim dışı · Giriş yapmış kullanıcı olmayan bir adres açınca Türkçe 404 sayfası görür"
---

# SupportJourneyE2E · unknownPage_showsNotFoundPage

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`SupportJourneyE2E` sınıfına `unknownPage_showsNotFoundPage` adlı test metodunu yaz. Test şunu doğrular: **Giriş yapmış kullanıcı olmayan bir adres açınca Türkçe 404 sayfası görür**

## Bağlam

- Modül belgesi: [docs/modules/contact-support.md](../../../docs/modules/contact-support.md)
- Geliştirme prompt'u: [docs/prompts/12-contact-support.md](../../../docs/prompts/12-contact-support.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Footer, İletişim, Destek ve 404 sayfaları`
- Test dosyası: `src/test/java/com/eventify/e2e/SupportJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** Ayşe giriş yapmış
- **When** `/boyle-bir-sayfa-yok` adresi açılır
- **Then**
  - `error-title` "Sayfa bulunamadı" olur

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Giriş yapmış kullanıcı olmayan bir adres açınca Türkçe 404 sayfası görür")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`SupportJourneyE2E` sınıfına eklenecek tek bir `unknownPage_showsNotFoundPage` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=SupportJourneyE2E#unknownPage_showsNotFoundPage'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
