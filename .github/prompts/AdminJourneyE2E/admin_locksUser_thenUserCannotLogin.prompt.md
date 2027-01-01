---
description: "F-05, F-02 · Admin bir kullanıcıyı kilitler, kilitli kullanıcı giriş yapamaz"
---

# AdminJourneyE2E · admin_locksUser_thenUserCannotLogin

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`AdminJourneyE2E` sınıfına `admin_locksUser_thenUserCannotLogin` adlı test metodunu yaz. Test şunu doğrular: **Admin bir kullanıcıyı kilitler, kilitli kullanıcı giriş yapamaz**

## Bağlam

- **F-05 · Kullanıcı yönetimi:** Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez.
- **F-02 · Giriş ve çıkış:** E-posta ve şifreyle giriş yapılır. Yanlış şifrede hata gösterilir. Kilitli hesap giriş yapamaz.
- Modül belgesi: [docs/modules/role-management.md](../../../docs/modules/role-management.md)
- Geliştirme prompt'u: [docs/prompts/05-role-management.md](../../../docs/prompts/05-role-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Admin paneli ve Kullanıcılar sayfası`
- Test dosyası: `src/test/java/com/eventify/e2e/AdminJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** Demo Admin ve Ali Veli (`ali@mail.com`) kayıtlı
- **When** admin Kullanıcılar sayfasında Ali'nin `lock-{id}` butonuna basar, çıkış yapar; Ali doğru şifreyle girmeye çalışır
- **Then**
  - `flash-success` görünür
  - Ali için `login-error` görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Admin bir kullanıcıyı kilitler, kilitli kullanıcı giriş yapamaz")` ve `@Tag("F-05")` `@Tag("F-02")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`AdminJourneyE2E` sınıfına eklenecek tek bir `admin_locksUser_thenUserCannotLogin` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminJourneyE2E#admin_locksUser_thenUserCannotLogin'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
