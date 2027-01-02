---
description: "F-09, F-08, F-15 · Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür"
---

# OrganizerJourneyE2E · organizer_managesCatalogEditsEvent_andSeesSales

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`OrganizerJourneyE2E` sınıfına `organizer_managesCatalogEditsEvent_andSeesSales` adlı test metodunu yaz. Test şunu doğrular: **Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür**

## Bağlam

- **F-09 · Katalog yönetimi:** Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı ya da kategori olamaz (büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır), mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez.
- **F-08 · Etkinlik yönetimi:** Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. İsteğe bağlı olarak ön sıralar (1. kategori) ve orta sıralar (2. kategori) için ayrı fiyat girilebilir. Bileti satılmış etkinlik silinemez.
- **F-15 · Satış raporu:** Organizatör kendi etkinliklerinin satılan bilet, doluluk ve gelirini görür. Admin tüm etkinliklerinkini görür.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Organizatör paneli: Sanatçılar, Mekanlar, Etkinliklerim, Satışlarım`
- Test dosyası: `src/test/java/com/eventify/e2e/OrganizerJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** organizatör Ayşe'nin A1 koltuğu satılmış 300 TL'lik "Hamlet" etkinliği var
- **When** Ayşe "Deniz Aksoy" sanatçısını ve il listesinden İstanbul seçerek 6 x 12 "Moda Sahnesi" mekanını ekler, Hamlet'in fiyatını 350, 1. kategori fiyatını 900 yapar, Satışlarım'ı açar
- **Then**
  - sanatçı ve mekan tablolarında yeni kayıtlar görünür
  - Hamlet satırında "₺350 - ₺900" görünür
  - satış "1 / 50", toplam satılan 1 olur

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür")` ve `@Tag("F-09")` `@Tag("F-08")` `@Tag("F-15")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`OrganizerJourneyE2E` sınıfına eklenecek tek bir `organizer_managesCatalogEditsEvent_andSeesSales` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrganizerJourneyE2E#organizer_managesCatalogEditsEvent_andSeesSales'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
