---
description: "F-19 · Müşteri etkinliği favoriye ekler, Favorilerim sayfasında görür ve oradan çıkarır"
---

# FollowJourneyE2E · customer_addsAndRemovesFavorite

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`FollowJourneyE2E` sınıfına `customer_addsAndRemovesFavorite` adlı test metodunu yaz. Test şunu doğrular: **Müşteri etkinliği favoriye ekler, Favorilerim sayfasında görür ve oradan çıkarır**

## Bağlam

- **F-19 · Favoriler:** Müşteri etkinliği favoriye ekler, ikinci basışta çıkarır. Favoriler Favorilerim sayfasında listelenir.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Sanatçı sayfası, zil, Favorilerim, kategori takibi, Senin için ve tükenen etkinlikte bekleme listesi`
- Test dosyası: `src/test/java/com/eventify/e2e/FollowJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** yaklaşan "Kuğu Gölü" etkinliği ve müşteri Can
- **When** Can etkinlik sayfasında favoriye ekler, menüden Favorilerim'e gider ve etkinliği oradan çıkarır
- **Then**
  - "favorilerine eklendi" mesajı ve "♥ Favorilerde" butonu görünür
  - Favorilerim'de sayı 1 olur
  - çıkarınca "favorilerinden çıkarıldı" mesajı görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Müşteri etkinliği favoriye ekler, Favorilerim sayfasında görür ve oradan çıkarır")` ve `@Tag("F-19")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`FollowJourneyE2E` sınıfına eklenecek tek bir `customer_addsAndRemovesFavorite` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowJourneyE2E#customer_addsAndRemovesFavorite'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
