---
description: "F-04 · Müşteri Hesabım sayfasından şifresini değiştirir ve yeni şifresiyle giriş yapar"
---

# AccountJourneyE2E · customer_changesPassword_andLogsInWithNewOne

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`AccountJourneyE2E` sınıfına `customer_changesPassword_andLogsInWithNewOne` adlı test metodunu yaz. Test şunu doğrular: **Müşteri Hesabım sayfasından şifresini değiştirir ve yeni şifresiyle giriş yapar**

## Bağlam

- **F-04 · Şifre değiştirme:** Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Hesabım → Profilim (fotoğraf ve telefon) ve Şifre sayfaları`
- Test dosyası: `src/test/java/com/eventify/e2e/AccountJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** Can Müşteri "Sifre1234" şifresiyle kayıtlı ve giriş yapmış
- **When** kullanıcı menüsünden Hesabım'a, oradan Şifre satırına gider; mevcut şifreyi ve iki kez "YeniSifre5678" girip kaydeder; çıkış yapıp yeni şifreyle girer
- **Then**
  - Hesabım'da rol "Müşteri" görünür
  - `password-success` mesajında "değiştirildi" geçer
  - yeni şifreyle giriş yapılır ve menüde "Can Müşteri" görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Müşteri Hesabım sayfasından şifresini değiştirir ve yeni şifresiyle giriş yapar")` ve `@Tag("F-04")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`AccountJourneyE2E` sınıfına eklenecek tek bir `customer_changesPassword_andLogsInWithNewOne` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AccountJourneyE2E#customer_changesPassword_andLogsInWithNewOne'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
