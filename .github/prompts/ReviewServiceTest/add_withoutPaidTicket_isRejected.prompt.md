---
description: "F-24 · Etkinliğe ödenmiş bileti olmayan müşteri değerlendirme yapamaz"
---

# ReviewServiceTest · add_withoutPaidTicket_isRejected

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`ReviewServiceTest` sınıfına `add_withoutPaidTicket_isRejected` adlı test metodunu yaz. Test şunu doğrular: **Etkinliğe ödenmiş bileti olmayan müşteri değerlendirme yapamaz**

## Bağlam

- **F-24 · Etkinlik değerlendirme:** Etkinlik başladıktan sonra o etkinliğe aktif (ödenmiş, iptal edilmemiş) bileti olan müşteri 1-5 puan ve isteğe bağlı en fazla 500 karakter yorum bırakır. Her müşteri bir etkinliği bir kez değerlendirir. Etkinlik sayfasında ortalama puan (bir ondalık) ve yorumlar en yeniden eskiye görünür, yorumcunun soyadı baş harfiyle kısaltılır. Müşteri kendi yorumunu, admin her yorumu silebilir.
- Modül belgesi: [docs/modules/review.md](../../../docs/modules/review.md)
- Geliştirme prompt'u: [docs/prompts/09-review.md](../../../docs/prompts/09-review.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.review.ReviewService`
- Test dosyası: `src/test/java/com/eventify/unit/ReviewServiceTest.java`
- Sınıftaki hazırlık: Yorum, etkinlik, bilet ve kullanıcı depoları ile `AuditService` taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir. Müşteri `musteri@eventify.local`, admin `admin@eventify.local`. `givenEvent(zaman)`, `givenPaidTicket(var mı)`, `givenReview(id, yazar)`, `form(puan, yorum)` yardımcıları vardır.

## Senaryo

- **Given** etkinlik dün bitti, müşterinin ödenmiş bileti yok
- **When** müşteri 4 puanla değerlendirme ekler
- **Then**
  - mesajında "bileti olan" geçen `ReviewException` fırlatılır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Etkinliğe ödenmiş bileti olmayan müşteri değerlendirme yapamaz")` ve `@Tag("F-24")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`ReviewServiceTest` sınıfına eklenecek tek bir `add_withoutPaidTicket_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=ReviewServiceTest#add_withoutPaidTicket_isRejected` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
