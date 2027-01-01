---
description: "F-14, F-23 · Bilet iptalinde indirimli tutar iade edilir, son bilet de iptal edilince ödeme tamamen iade olur"
---

# OrderServiceTest · cancelTicket_refundsPaidPrice

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`OrderServiceTest` sınıfına `cancelTicket_refundsPaidPrice` adlı test metodunu yaz. Test şunu doğrular: **Bilet iptalinde indirimli tutar iade edilir, son bilet de iptal edilince ödeme tamamen iade olur**

## Bağlam

- **F-14 · Biletlerim ve iptal:** Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır.
- **F-23 · Sipariş ve ödeme kaydı:** Her başarılı ödeme bir sipariş (biletler, ara toplam, indirim, ödenen tutar) ve tekil `PAY-` referanslı bir ödeme kaydı oluşturur. Ödenen tutar 0 ise ödeme yöntemi Ücretsiz, değilse Kart olur. Bilet iptal edilince o biletin indirimli tutarı iade edilir; siparişte iptal edilmemiş bilet kaldıysa ödeme Kısmi iade, hepsi iptal edildiyse İade edildi olur. Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.order.OrderService`
- Test dosyası: `src/test/java/com/eventify/unit/OrderServiceTest.java`
- Sınıftaki hazırlık: `TicketService`, `TicketRepository`, `TicketOrderRepository`, `PaymentRepository` ve `CouponService` taklit edilir. `ticketService.now()` 22 Aralık 2026 12:00 döner, sipariş ve ödeme depoları verileni geri döner. Müşteri `musteri@eventify.local`. `event(fiyat)`, `held(etkinlik, koltuk)`, `coupon(kod, yüzde)` ve `cancel(bilet)` yardımcıları vardır.

## Senaryo

- **Given** HOSGELDIN10 (%10) kuponuyla 300 TL'lik iki bilet alınmış, siparişin ödemesi var
- **When** önce birinci, sonra ikinci bilet `cancelTicket` ile iptal edilir
- **Then**
  - ilk iptalden sonra iade tutarı 270, ödeme durumu `PARTIALLY_REFUNDED` olur
  - ikinci iptalden sonra iade tutarı 540 ve ödeme `REFUNDED` olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Bilet iptalinde indirimli tutar iade edilir, son bilet de iptal edilince ödeme tamamen iade olur")` ve `@Tag("F-14")` `@Tag("F-23")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`OrderServiceTest` sınıfına eklenecek tek bir `cancelTicket_refundsPaidPrice` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=OrderServiceTest#cancelTicket_refundsPaidPrice` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
