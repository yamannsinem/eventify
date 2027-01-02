---
description: "F-11 · Salon ön, orta ve arka olarak üç fiyat kategorisine ayrılır, boş kategori standart fiyatı kullanır"
---

# EventServiceTest · priceZones_splitRowsIntoThreeCategories

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`EventServiceTest` sınıfına `priceZones_splitRowsIntoThreeCategories` adlı test metodunu yaz. Test şunu doğrular: **Salon ön, orta ve arka olarak üç fiyat kategorisine ayrılır, boş kategori standart fiyatı kullanır**

## Bağlam

- **F-11 · Koltuk seçimi:** Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. Salon sıralara göre üç fiyat kategorisine ayrılır: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalanı 3. kategori (standart fiyat). Her koltuğun fiyatı kategorisinden gelir, fiyatı girilmemiş kategori standart fiyatı kullanır; ödeme tutarı seçilen koltukların fiyatları toplamıdır.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.EventService`
- Test dosyası: `src/test/java/com/eventify/unit/EventServiceTest.java`
- Sınıftaki hazırlık: Etkinlik, kategori, sanatçı, mekan, kullanıcı ve bilet depoları taklit edilir. Saat 22 Aralık 2026 Salı 12:00 olarak sabittir. `event(ad, sanatçı, mekan, zaman, fiyat)` yardımcısı İstanbul'daki bir mekanda, "Konser" kategorisinde etkinlik üretir.

## Senaryo

- **Given** 9 sıra x 10 koltuklu salonda standart fiyatı 300 TL olan bir etkinlik
- **When** önce kategori fiyatı verilmeden, sonra 1. kategori 900 ve 2. kategori 600 TL verilerek, en son yalnızca 2. kategori 450 TL verilerek koltuk fiyatları sorulur
- **Then**
  - kategori fiyatı yokken fiyat kategorisi yoktur ve her koltuk 300 TL'dir
  - A-C sıraları 900, D-F sıraları 600, G-I sıraları 300 TL olur; en düşük fiyat 300 TL'dir
  - fiyat kategorileri `PriceZone(1, "A-C", 900)`, `PriceZone(2, "D-F", 600)`, `PriceZone(3, "G-I", 300)` olarak listelenir
  - 1. kategori fiyatı boşsa A sırası standart fiyatı (300) kullanır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Salon ön, orta ve arka olarak üç fiyat kategorisine ayrılır, boş kategori standart fiyatı kullanır")` ve `@Tag("F-11")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`EventServiceTest` sınıfına eklenecek tek bir `priceZones_splitRowsIntoThreeCategories` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=EventServiceTest#priceZones_splitRowsIntoThreeCategories` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
