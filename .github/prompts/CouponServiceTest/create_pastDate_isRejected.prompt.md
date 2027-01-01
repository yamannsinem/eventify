---
description: "F-21 · Son geçerlilik tarihi geçmiş bir gün olamaz, bugün olabilir"
---

# CouponServiceTest · create_pastDate_isRejected

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`CouponServiceTest` sınıfına `create_pastDate_isRejected` adlı test metodunu yaz. Test şunu doğrular: **Son geçerlilik tarihi geçmiş bir gün olamaz, bugün olabilir**

## Bağlam

- **F-21 · Kupon yönetimi:** Admin kupon oluşturur: kod 4-20 harf veya rakamdır ve büyük harfe çevrilerek saklanır, indirim %1-90, kullanım hakkı 1-1000 arasındadır, son geçerlilik tarihi bugünden önce olamaz. Aynı kod ikinci kez oluşturulamaz. Admin kuponu kapatıp yeniden açabilir.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.order.CouponService`
- Test dosyası: `src/test/java/com/eventify/unit/CouponServiceTest.java`
- Sınıftaki hazırlık: `CouponRepository` ve `AuditService` taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir (`TODAY` bu günün tarihi). `save` verilen kuponu geri döner. `form(kod, sonGün)` yardımcısı %25 indirimli, 50 kullanım hakkı olan bir `CouponForm` üretir. Admin `admin@eventify.local`.

## Senaryo

- **Given** bugün 22 Aralık 2026
- **When** önce son günü dün olan "ESKI", sonra son günü bugün olan "BUGUN" kuponu oluşturulur
- **Then**
  - ilki için alanı `validUntil` olan `CouponException` fırlatılır
  - ikincisi kabul edilir ve son günü bugün olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Son geçerlilik tarihi geçmiş bir gün olamaz, bugün olabilir")` ve `@Tag("F-21")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`CouponServiceTest` sınıfına eklenecek tek bir `create_pastDate_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=CouponServiceTest#create_pastDate_isRejected` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
