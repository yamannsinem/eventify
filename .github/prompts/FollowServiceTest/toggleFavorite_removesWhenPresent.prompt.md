---
description: "F-19 · Favorideki etkinliğe tekrar basılınca favoriden çıkar"
---

# FollowServiceTest · toggleFavorite_removesWhenPresent

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FollowServiceTest` sınıfına `toggleFavorite_removesWhenPresent` adlı test metodunu yaz. Test şunu doğrular: **Favorideki etkinliğe tekrar basılınca favoriden çıkar**

## Bağlam

- **F-19 · Favoriler:** Müşteri etkinliği favoriye ekler, ikinci basışta çıkarır. Favoriler Favorilerim sayfasında listelenir.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/10-notification.md](../../../docs/prompts/10-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.follow.FollowService`
- Test dosyası: `src/test/java/com/eventify/unit/FollowServiceTest.java`
- Sınıftaki hazırlık: Takip, favori, sanatçı, kategori, etkinlik ve kullanıcı depoları taklit edilir. Saat 24 Aralık 2026 12:00 olarak sabittir. Müşteri `musteri@eventify.local`; 1 numaralı sanatçı "Gri Kuşlar", 10 numaralı kategori "Tiyatro" depodan döner.

## Senaryo

- **Given** 5 numaralı etkinlik müşterinin favorilerinde
- **When** `toggleFavorite(EMAIL, 5L)` çağrılır
- **Then**
  - `false` döner
  - favori silinir, yeni kayıt eklenmez

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Favorideki etkinliğe tekrar basılınca favoriden çıkar")` ve `@Tag("F-19")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FollowServiceTest` sınıfına eklenecek tek bir `toggleFavorite_removesWhenPresent` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FollowServiceTest#toggleFavorite_removesWhenPresent` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
