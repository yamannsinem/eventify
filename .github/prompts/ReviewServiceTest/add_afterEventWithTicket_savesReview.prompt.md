---
description: "F-24 · Bileti olan müşteri etkinlikten sonra puan ve yorum bırakır, boş yorum kaydedilmez"
---

# ReviewServiceTest · add_afterEventWithTicket_savesReview

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`ReviewServiceTest` sınıfına `add_afterEventWithTicket_savesReview` adlı test metodunu yaz. Test şunu doğrular: **Bileti olan müşteri etkinlikten sonra puan ve yorum bırakır, boş yorum kaydedilmez**

## Bağlam

- **F-24 · Etkinlik değerlendirme:** Etkinlik başladıktan sonra o etkinliğe aktif (ödenmiş, iptal edilmemiş) bileti olan müşteri 1-5 puan ve isteğe bağlı en fazla 500 karakter yorum bırakır. Her müşteri bir etkinliği bir kez değerlendirir. Etkinlik sayfasında ortalama puan (bir ondalık) ve yorumlar en yeniden eskiye görünür, yorumcunun soyadı baş harfiyle kısaltılır. Müşteri kendi yorumunu, admin her yorumu silebilir.
- Modül belgesi: [docs/modules/review.md](../../../docs/modules/review.md)
- Geliştirme prompt'u: [docs/prompts/09-review.md](../../../docs/prompts/09-review.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.review.ReviewService`
- Test dosyası: `src/test/java/com/eventify/unit/ReviewServiceTest.java`
- Sınıftaki hazırlık: Yorum, etkinlik, bilet ve kullanıcı depoları ile `AuditService` taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir. Müşteri `musteri@eventify.local`, admin `admin@eventify.local`. `givenEvent(zaman)`, `givenPaidTicket(var mı)`, `givenReview(id, yazar)`, `form(puan, yorum)` yardımcıları vardır.

## Senaryo

- **Given** etkinlik dün bitti, müşterinin ödenmiş bileti var
- **When** önce 5 puan ve "  Harika bir geceydi.  " yorumu, sonra 4 puan ve yalnızca boşluktan oluşan yorum eklenir
- **Then**
  - ilk yorumun puanı 5, metni kırpılmış "Harika bir geceydi." ve etkinliği doğru olur
  - boş yorum `null` kaydedilir
  - `canReview` true döner

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Bileti olan müşteri etkinlikten sonra puan ve yorum bırakır, boş yorum kaydedilmez")` ve `@Tag("F-24")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`ReviewServiceTest` sınıfına eklenecek tek bir `add_afterEventWithTicket_savesReview` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=ReviewServiceTest#add_afterEventWithTicket_savesReview` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
