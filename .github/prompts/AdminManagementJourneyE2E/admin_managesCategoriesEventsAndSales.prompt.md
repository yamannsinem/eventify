---
description: "F-09, F-08, F-15 · Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür"
---

# AdminManagementJourneyE2E · admin_managesCategoriesEventsAndSales

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`AdminManagementJourneyE2E` sınıfına `admin_managesCategoriesEventsAndSales` adlı test metodunu yaz. Test şunu doğrular: **Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür**

## Bağlam

- **F-09 · Katalog yönetimi:** Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı ya da kategori olamaz (büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır), mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez.
- **F-08 · Etkinlik yönetimi:** Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. İsteğe bağlı olarak ön sıralar (1. kategori) ve orta sıralar (2. kategori) için ayrı fiyat girilebilir. Bileti satılmış etkinlik silinemez.
- **F-15 · Satış raporu:** Organizatör kendi etkinliklerinin satılan bilet, doluluk ve gelirini görür. Admin tüm etkinliklerinkini görür.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Admin paneli: Kategoriler, Tüm etkinlikler, Satışlar`
- Test dosyası: `src/test/java/com/eventify/e2e/AdminManagementJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** Ayşe'nin biri A1 koltuğu satılmış "Hamlet", biri bileti olmayan "Cimri" iki etkinliği var
- **When** admin "Opera" kategorisini ekler, Tüm etkinlikler'de Cimri'yi siler, Satışlar sayfasını açar
- **Then**
  - "Opera" başarı mesajında ve kategori tablosunda görünür
  - Cimri'nin satırı kaybolur, Hamlet kalır
  - Hamlet için satış "1 / 50", toplam satılan 1 görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür")` ve `@Tag("F-09")` `@Tag("F-08")` `@Tag("F-15")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`AdminManagementJourneyE2E` sınıfına eklenecek tek bir `admin_managesCategoriesEventsAndSales` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminManagementJourneyE2E#admin_managesCategoriesEventsAndSales'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
