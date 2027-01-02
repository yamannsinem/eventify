---
description: "F-11, F-12 · Başkasının aldığı koltuk seçilemez"
---

# TicketServiceTest · holdSeats_takenSeat_isRejected

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`TicketServiceTest` sınıfına `holdSeats_takenSeat_isRejected` adlı test metodunu yaz. Test şunu doğrular: **Başkasının aldığı koltuk seçilemez**

## Bağlam

- **F-11 · Koltuk seçimi:** Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. Salon sıralara göre üç fiyat kategorisine ayrılır: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalanı 3. kategori (standart fiyat). Her koltuğun fiyatı kategorisinden gelir, fiyatı girilmemiş kategori standart fiyatı kullanır; ödeme tutarı seçilen koltukların fiyatları toplamıdır.
- **F-12 · Geçici ayırma:** Seçilen koltuklar 10 dakika müşteriye ayrılır. Süre dolunca koltuk başka müşteriye açılır. Aynı koltuk iki kişiye satılamaz. Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır, yani kendi ayırdığı koltuğu tekrar seçebilir. Başka müşterinin ayırdığı koltuk seçilemez.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ticket.TicketService`
- Test dosyası: `src/test/java/com/eventify/unit/TicketServiceTest.java`
- Sınıftaki hazırlık: Bilet, etkinlik ve kullanıcı depoları taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir. 1 numaralı etkinlik 3 gün sonra, 300 TL, 5 sıra x 10 koltuklu bir salondadır. Müşteri `musteri@eventify.local`. `saveAllAndFlush` verilen biletleri geri döner.

## Senaryo

- **Given** A1 koltuğu başka bir müşteri adına ayrılmış
- **When** müşteri A1'i seçer
- **Then**
  - mesajında "A1" geçen `TicketException` fırlatılır
  - `saveAllAndFlush` çağrılmaz

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Başkasının aldığı koltuk seçilemez")` ve `@Tag("F-11")` `@Tag("F-12")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`TicketServiceTest` sınıfına eklenecek tek bir `holdSeats_takenSeat_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=TicketServiceTest#holdSeats_takenSeat_isRejected` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
