---
description: "F-18, G-04 · Başka müşterinin bildirimi açılamaz ve okunmamış kalır"
---

# NotificationServiceTest · open_otherCustomersNotification_isDenied

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`NotificationServiceTest` sınıfına `open_otherCustomersNotification_isDenied` adlı test metodunu yaz. Test şunu doğrular: **Başka müşterinin bildirimi açılamaz ve okunmamış kalır**

## Bağlam

- **F-18 · Yeni etkinlik bildirimi:** Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz.
- **G-04 · Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.:** Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/10-notification.md](../../../docs/prompts/10-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.follow.NotificationService`
- Test dosyası: `src/test/java/com/eventify/unit/NotificationServiceTest.java`
- Sınıftaki hazırlık: Bildirim ve takip depoları taklit edilir. Saat 24 Aralık 2026 12:00 olarak sabittir. 9 numaralı "Trabzon Rock Gecesi" etkinliği 3 numaralı "Gri Kuşlar" sanatçısına ve 4 numaralı "Konser" kategorisine aittir. Müşteriler Ayşe (`ayse@eventify.local`) ve Can (`can@eventify.local`). `captureSaved()` toplu kaydedilen bildirimleri yakalar.

## Senaryo

- **Given** 1 numaralı bildirim Ayşe'ye ait
- **When** Can bu bildirimi açmak ister
- **Then**
  - `AccessDeniedException` fırlatılır
  - bildirim okunmamış kalır ve kaydedilmez

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Başka müşterinin bildirimi açılamaz ve okunmamış kalır")` ve `@Tag("F-18")` `@Tag("G-04")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`NotificationServiceTest` sınıfına eklenecek tek bir `open_otherCustomersNotification_isDenied` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=NotificationServiceTest#open_otherCustomersNotification_isDenied` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
