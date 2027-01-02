---
description: "F-17, F-20 · Müşteri kategoriyi takip eder, ana sayfada ve Senin için sayfasında o kategorinin etkinliklerini görür"
---

# FollowJourneyE2E · customer_followsCategory_andSeesFeed

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`FollowJourneyE2E` sınıfına `customer_followsCategory_andSeesFeed` adlı test metodunu yaz. Test şunu doğrular: **Müşteri kategoriyi takip eder, ana sayfada ve Senin için sayfasında o kategorinin etkinliklerini görür**

## Bağlam

- **F-17 · Kategori takibi:** Müşteri kategori sayfasından kategoriyi takip eder ve bırakır. Takip ettikleri Takip ettiklerim sayfasında listelenir.
- **F-20 · Kişisel akış:** Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir. Ana sayfada ilk beşi görünür.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Sanatçı sayfası, zil, Favorilerim, kategori takibi, Senin için ve tükenen etkinlikte bekleme listesi`
- Test dosyası: `src/test/java/com/eventify/e2e/FollowJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** Tiyatro kategorisinde yaklaşan "Hamlet" ve müşteri Can
- **When** Can Tiyatro kategori sayfasında "Bu kategoriyi takip et"e basar, ana sayfayı ve Senin için sayfasını açar
- **Then**
  - "Tiyatro kategorisi takip ediliyor" mesajı ve takibi bırak butonu görünür
  - ana sayfadaki "Senin için" şeridinde Hamlet görünür
  - Senin için sayfasında sayı 1 olur

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Müşteri kategoriyi takip eder, ana sayfada ve Senin için sayfasında o kategorinin etkinliklerini görür")` ve `@Tag("F-17")` `@Tag("F-20")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`FollowJourneyE2E` sınıfına eklenecek tek bir `customer_followsCategory_andSeesFeed` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowJourneyE2E#customer_followsCategory_andSeesFeed'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
