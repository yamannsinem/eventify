---
description: "F-22 · Kupon son geçerlilik günü boyunca kullanılabilir"
---

# CouponServiceTest · findUsable_onLastDay_isAccepted

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`CouponServiceTest` sınıfına `findUsable_onLastDay_isAccepted` adlı test metodunu yaz. Test şunu doğrular: **Kupon son geçerlilik günü boyunca kullanılabilir**

## Bağlam

- **F-22 · Kuponla ödeme:** Müşteri ödeme sayfasında kupon kodu yazabilir, kod büyük küçük harf ayırmaz. Kupon her bilet fiyatından yüzde indirim yapar, indirim her bilette tam liraya aşağı yuvarlanır. Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon veya ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir. Başarılı ödemede kuponun kullanım sayısı 1 artar.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.order.CouponService`
- Test dosyası: `src/test/java/com/eventify/unit/CouponServiceTest.java`
- Sınıftaki hazırlık: `CouponRepository` ve `AuditService` taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir (`TODAY` bu günün tarihi). `save` verilen kuponu geri döner. `form(kod, sonGün)` yardımcısı %25 indirimli, 50 kullanım hakkı olan bir `CouponForm` üretir. Admin `admin@eventify.local`.

## Senaryo

- **Given** son günü bugün olan, 5 kullanım hakkı olan "KIS25" kuponu
- **When** `findUsable(" Kis25 ", 600)` çağrılır
- **Then**
  - aynı kupon nesnesi döner

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Kupon son geçerlilik günü boyunca kullanılabilir")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`CouponServiceTest` sınıfına eklenecek tek bir `findUsable_onLastDay_isAccepted` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=CouponServiceTest#findUsable_onLastDay_isAccepted` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
