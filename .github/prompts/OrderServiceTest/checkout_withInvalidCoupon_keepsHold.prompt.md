---
description: "F-22 · Geçersiz kuponla ödeme yapılmaz, koltuklar ayrılmış kalır"
---

# OrderServiceTest · checkout_withInvalidCoupon_keepsHold

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`OrderServiceTest` sınıfına `checkout_withInvalidCoupon_keepsHold` adlı test metodunu yaz. Test şunu doğrular: **Geçersiz kuponla ödeme yapılmaz, koltuklar ayrılmış kalır**

## Bağlam

- **F-22 · Kuponla ödeme:** Müşteri ödeme sayfasında kupon kodu yazabilir, kod büyük küçük harf ayırmaz. Kupon her bilet fiyatından yüzde indirim yapar, indirim her bilette tam liraya aşağı yuvarlanır. Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon veya ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir. Başarılı ödemede kuponun kullanım sayısı 1 artar.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.order.OrderService`
- Test dosyası: `src/test/java/com/eventify/unit/OrderServiceTest.java`
- Sınıftaki hazırlık: `TicketService`, `TicketRepository`, `TicketOrderRepository`, `PaymentRepository` ve `CouponService` taklit edilir. `ticketService.now()` 22 Aralık 2026 12:00 döner, sipariş ve ödeme depoları verileni geri döner. Müşteri `musteri@eventify.local`. `event(fiyat)`, `held(etkinlik, koltuk)`, `coupon(kod, yüzde)` ve `cancel(bilet)` yardımcıları vardır.

## Senaryo

- **Given** A1 koltuğu ayrılmış, "YOK" kodu `CouponException("Kupon kodu geçersiz.")` fırlatıyor
- **When** bu kodla ödeme yapılmak istenir
- **Then**
  - `CouponException` fırlatılır
  - bilet `HELD` kalır
  - sipariş kaydedilmez

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Geçersiz kuponla ödeme yapılmaz, koltuklar ayrılmış kalır")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`OrderServiceTest` sınıfına eklenecek tek bir `checkout_withInvalidCoupon_keepsHold` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=OrderServiceTest#checkout_withInvalidCoupon_keepsHold` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
