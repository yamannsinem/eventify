---
description: "F-16 · Sanatçı ilk kez takip edilince takip kaydı oluşur"
---

# FollowServiceTest · followArtist_createsFollow

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FollowServiceTest` sınıfına `followArtist_createsFollow` adlı test metodunu yaz. Test şunu doğrular: **Sanatçı ilk kez takip edilince takip kaydı oluşur**

## Bağlam

- **F-16 · Sanatçı takibi:** Yalnızca müşteri takip eder. Aynı sanatçı ikinci kez takip edilse de tek kayıt olur. Sanatçı sayfasında takipçi sayısı görünür. Takip bırakılabilir.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/10-notification.md](../../../docs/prompts/10-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.follow.FollowService`
- Test dosyası: `src/test/java/com/eventify/unit/FollowServiceTest.java`
- Sınıftaki hazırlık: Takip, favori, sanatçı, kategori, etkinlik ve kullanıcı depoları taklit edilir. Saat 24 Aralık 2026 12:00 olarak sabittir. Müşteri `musteri@eventify.local`; 1 numaralı sanatçı "Gri Kuşlar", 10 numaralı kategori "Tiyatro" depodan döner.

## Senaryo

- **Given** müşteri Gri Kuşlar'ı takip etmiyor
- **When** `followArtist(EMAIL, 1L)` çağrılır
- **Then**
  - bir `ArtistFollow` kaydedilir

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Sanatçı ilk kez takip edilince takip kaydı oluşur")` ve `@Tag("F-16")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FollowServiceTest` sınıfına eklenecek tek bir `followArtist_createsFollow` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FollowServiceTest#followArtist_createsFollow` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
