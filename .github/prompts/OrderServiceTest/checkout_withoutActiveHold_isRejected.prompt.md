---
description: "F-13 · Ayırma süresi dolmuşsa ödeme yapılamaz ve sipariş oluşmaz"
---

# OrderServiceTest · checkout_withoutActiveHold_isRejected

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`OrderServiceTest` sınıfına `checkout_withoutActiveHold_isRejected` adlı test metodunu yaz. Test şunu doğrular: **Ayırma süresi dolmuşsa ödeme yapılamaz ve sipariş oluşmaz**

## Bağlam

- **F-13 · Ödeme:** Demo ödeme ile ayrılan koltuklar bilete dönüşür, her biletin tekil kodu olur. Ayırma süresi dolmuşsa ödeme yapılamaz.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.order.OrderService`
- Test dosyası: `src/test/java/com/eventify/unit/OrderServiceTest.java`
- Sınıftaki hazırlık: `TicketService`, `TicketRepository`, `TicketOrderRepository`, `PaymentRepository` ve `CouponService` taklit edilir. `ticketService.now()` 22 Aralık 2026 12:00 döner, sipariş ve ödeme depoları verileni geri döner. Müşteri `musteri@eventify.local`. `event(fiyat)`, `held(etkinlik, koltuk)`, `coupon(kod, yüzde)` ve `cancel(bilet)` yardımcıları vardır.

## Senaryo

- **Given** müşterinin 1 numaralı etkinlikte aktif ayırması yok
- **When** `checkout(1L, EMAIL, null)` çağrılır
- **Then**
  - `TicketException` fırlatılır
  - sipariş ve ödeme kaydedilmez

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Ayırma süresi dolmuşsa ödeme yapılamaz ve sipariş oluşmaz")` ve `@Tag("F-13")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`OrderServiceTest` sınıfına eklenecek tek bir `checkout_withoutActiveHold_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=OrderServiceTest#checkout_withoutActiveHold_isRejected` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
