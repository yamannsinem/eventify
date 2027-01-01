---
description: "F-20 · Hiçbir şey takip etmeyen müşterinin akışı boştur"
---

# FollowServiceTest · feed_withoutFollows_isEmpty

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FollowServiceTest` sınıfına `feed_withoutFollows_isEmpty` adlı test metodunu yaz. Test şunu doğrular: **Hiçbir şey takip etmeyen müşterinin akışı boştur**

## Bağlam

- **F-20 · Kişisel akış:** Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir. Ana sayfada ilk dördü görünür.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/10-notification.md](../../../docs/prompts/10-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.follow.FollowService`
- Test dosyası: `src/test/java/com/eventify/unit/FollowServiceTest.java`
- Sınıftaki hazırlık: Takip, favori, sanatçı, kategori, etkinlik ve kullanıcı depoları taklit edilir. Saat 24 Aralık 2026 12:00 olarak sabittir. Müşteri `musteri@eventify.local`; 1 numaralı sanatçı "Gri Kuşlar", 10 numaralı kategori "Tiyatro" depodan döner.

## Senaryo

- **Given** müşteri hiçbir sanatçı ya da kategori takip etmiyor
- **When** `feed(EMAIL)` çağrılır
- **Then**
  - boş liste döner
  - etkinlik deposuna hiç gidilmez (`verifyNoInteractions`)

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Hiçbir şey takip etmeyen müşterinin akışı boştur")` ve `@Tag("F-20")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FollowServiceTest` sınıfına eklenecek tek bir `feed_withoutFollows_isEmpty` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FollowServiceTest#feed_withoutFollows_isEmpty` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
