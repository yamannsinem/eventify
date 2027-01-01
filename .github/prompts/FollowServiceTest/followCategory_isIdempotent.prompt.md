---
description: "F-17 · Zaten takip edilen kategori ikinci kez kaydedilmez"
---

# FollowServiceTest · followCategory_isIdempotent

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FollowServiceTest` sınıfına `followCategory_isIdempotent` adlı test metodunu yaz. Test şunu doğrular: **Zaten takip edilen kategori ikinci kez kaydedilmez**

## Bağlam

- **F-17 · Kategori takibi:** Müşteri kategori sayfasından kategoriyi takip eder ve bırakır. Takip ettikleri Takip ettiklerim sayfasında listelenir.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.follow.FollowService`
- Test dosyası: `src/test/java/com/eventify/unit/FollowServiceTest.java`
- Sınıftaki hazırlık: Takip, favori, sanatçı, kategori, etkinlik ve kullanıcı depoları taklit edilir. Saat 24 Aralık 2026 12:00 olarak sabittir. Müşteri `musteri@eventify.local`; 1 numaralı sanatçı "Gri Kuşlar", 10 numaralı kategori "Tiyatro" depodan döner.

## Senaryo

- **Given** müşteri Tiyatro kategorisini zaten takip ediyor
- **When** `followCategory(EMAIL, 10L)` yeniden çağrılır
- **Then**
  - yeni `CategoryFollow` kaydedilmez

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Zaten takip edilen kategori ikinci kez kaydedilmez")` ve `@Tag("F-17")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FollowServiceTest` sınıfına eklenecek tek bir `followCategory_isIdempotent` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FollowServiceTest#followCategory_isIdempotent` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
