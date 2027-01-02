---
description: "F-22 · Müşteri Profilim sayfasından fotoğraf yükler ve telefonunu ekler, fotoğraf menüde görünür"
---

# AccountJourneyE2E · customer_uploadsPhoto_andAddsPhone

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`AccountJourneyE2E` sınıfına `customer_uploadsPhoto_andAddsPhone` adlı test metodunu yaz. Test şunu doğrular: **Müşteri Profilim sayfasından fotoğraf yükler ve telefonunu ekler, fotoğraf menüde görünür**

## Bağlam

- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Hesabım → Profilim (fotoğraf ve telefon) ve Şifre sayfaları`
- Test dosyası: `src/test/java/com/eventify/e2e/AccountJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** müşteri Can (`can@eventify.local`) kayıtlı, fotoğrafı ve telefonu yok
- **When** Can giriş yapar, Hesabım'dan Profil fotoğrafı satırına tıklar, `test-avatar.png` dosyasını seçip yükler, telefonu "0555 123 45 67" yazıp kaydeder ve Hesabım'a döner
- **Then**
  - Hesabım'da önce fotoğraf "Yok" görünür
  - yüklemeden sonra "Profil fotoğrafın güncellendi" mesajı, önizleme ve menüde `nav-avatar` görünür
  - kaydedince "güncellendi" mesajı görünür
  - Hesabım'da telefon "0555 123 45 67", fotoğraf "Yüklendi" görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Müşteri Profilim sayfasından fotoğraf yükler ve telefonunu ekler, fotoğraf menüde görünür")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`AccountJourneyE2E` sınıfına eklenecek tek bir `customer_uploadsPhoto_andAddsPhone` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AccountJourneyE2E#customer_uploadsPhoto_andAddsPhone'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
