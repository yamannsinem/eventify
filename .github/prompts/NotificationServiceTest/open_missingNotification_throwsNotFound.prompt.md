---
description: "F-18 · Olmayan bildirim açılmak istenirse bulunamadı hatası verilir"
---

# NotificationServiceTest · open_missingNotification_throwsNotFound

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`NotificationServiceTest` sınıfına `open_missingNotification_throwsNotFound` adlı test metodunu yaz. Test şunu doğrular: **Olmayan bildirim açılmak istenirse bulunamadı hatası verilir**

## Bağlam

- **F-18 · Yeni etkinlik bildirimi:** Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/10-notification.md](../../../docs/prompts/10-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.follow.NotificationService`
- Test dosyası: `src/test/java/com/eventify/unit/NotificationServiceTest.java`
- Sınıftaki hazırlık: Bildirim ve takip depoları taklit edilir. Saat 24 Aralık 2026 12:00 olarak sabittir. 9 numaralı "Trabzon Rock Gecesi" etkinliği 3 numaralı "Gri Kuşlar" sanatçısına ve 4 numaralı "Konser" kategorisine aittir. Müşteriler Ayşe (`ayse@eventify.local`) ve Can (`can@eventify.local`). `captureSaved()` toplu kaydedilen bildirimleri yakalar.

## Senaryo

- **Given** 99 numaralı bildirim yok
- **When** `open(99L, "ayse@eventify.local")` çağrılır
- **Then**
  - `NotFoundException` fırlatılır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Olmayan bildirim açılmak istenirse bulunamadı hatası verilir")` ve `@Tag("F-18")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`NotificationServiceTest` sınıfına eklenecek tek bir `open_missingNotification_throwsNotFound` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=NotificationServiceTest#open_missingNotification_throwsNotFound` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
