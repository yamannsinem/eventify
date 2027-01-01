---
description: "F-24, G-04 · Müşteri başkasının yorumunu silemez"
---

# ReviewServiceTest · delete_othersReview_isForbidden

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`ReviewServiceTest` sınıfına `delete_othersReview_isForbidden` adlı test metodunu yaz. Test şunu doğrular: **Müşteri başkasının yorumunu silemez**

## Bağlam

- **F-24 · Etkinlik değerlendirme:** Etkinlik başladıktan sonra o etkinliğe aktif (ödenmiş, iptal edilmemiş) bileti olan müşteri 1-5 puan ve isteğe bağlı en fazla 500 karakter yorum bırakır. Her müşteri bir etkinliği bir kez değerlendirir. Etkinlik sayfasında ortalama puan (bir ondalık) ve yorumlar en yeniden eskiye görünür, yorumcunun soyadı baş harfiyle kısaltılır. Müşteri kendi yorumunu, admin her yorumu silebilir.
- **G-04 · Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.:** Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.
- Modül belgesi: [docs/modules/review.md](../../../docs/modules/review.md)
- Geliştirme prompt'u: [docs/prompts/09-review.md](../../../docs/prompts/09-review.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.review.ReviewService`
- Test dosyası: `src/test/java/com/eventify/unit/ReviewServiceTest.java`
- Sınıftaki hazırlık: Yorum, etkinlik, bilet ve kullanıcı depoları ile `AuditService` taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir. Müşteri `musteri@eventify.local`, admin `admin@eventify.local`. `givenEvent(zaman)`, `givenPaidTicket(var mı)`, `givenReview(id, yazar)`, `form(puan, yorum)` yardımcıları vardır.

## Senaryo

- **Given** 9 numaralı yorum müşteriye ait
- **When** `baska@eventify.local` admin olmadan yorumu silmek ister
- **Then**
  - `AccessDeniedException` fırlatılır
  - yorum silinmez

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Müşteri başkasının yorumunu silemez")` ve `@Tag("F-24")` `@Tag("G-04")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`ReviewServiceTest` sınıfına eklenecek tek bir `delete_othersReview_isForbidden` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=ReviewServiceTest#delete_othersReview_isForbidden` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
