---
description: "F-11, F-13 · Ziyaretçi giriş yapar, iki koltuk seçer, öder ve biletlerini görür"
---

# TicketJourneyE2E · customer_buysTwoSeats

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`TicketJourneyE2E` sınıfına `customer_buysTwoSeats` adlı test metodunu yaz. Test şunu doğrular: **Ziyaretçi giriş yapar, iki koltuk seçer, öder ve biletlerini görür**

## Bağlam

- **F-11 · Koltuk seçimi:** Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. Salon sıralara göre üç fiyat kategorisine ayrılır: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalanı 3. kategori (standart fiyat). Her koltuğun fiyatı kategorisinden gelir, fiyatı girilmemiş kategori standart fiyatı kullanır; ödeme tutarı seçilen koltukların fiyatları toplamıdır.
- **F-13 · Ödeme:** Demo ödeme ile ayrılan koltuklar bilete dönüşür, her biletin tekil kodu olur. Ayırma süresi dolmuşsa ödeme yapılamaz.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Salon planı, ödeme ve Biletlerim`
- Test dosyası: `src/test/java/com/eventify/e2e/TicketJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** 5 gün sonraki 300 TL'lik etkinlik ve müşteri Can
- **When** ziyaretçi etkinlik sayfasında "Bilet almak için giriş yap"a basar, giriş yapar, A1 ve A2'yi seçip ayırır ve öder
- **Then**
  - seçilen koltuklar "A1, A2" görünür
  - ödeme sayfasında toplam "₺600" görünür
  - ödemeden sonra "2 biletin" mesajı ve Biletlerim'de bilet sayısı 2 görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Ziyaretçi giriş yapar, iki koltuk seçer, öder ve biletlerini görür")` ve `@Tag("F-11")` `@Tag("F-13")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`TicketJourneyE2E` sınıfına eklenecek tek bir `customer_buysTwoSeats` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=TicketJourneyE2E#customer_buysTwoSeats'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
