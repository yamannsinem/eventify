---
description: "F-18 · Sanatçıyı ve kategoriyi birlikte takip eden müşteriye tek bildirim gider"
---

# NotificationServiceTest · notifyFollowers_sendsOneNotificationPerCustomer

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`NotificationServiceTest` sınıfına `notifyFollowers_sendsOneNotificationPerCustomer` adlı test metodunu yaz. Test şunu doğrular: **Sanatçıyı ve kategoriyi birlikte takip eden müşteriye tek bildirim gider**

## Bağlam

- **F-18 · Yeni etkinlik bildirimi:** Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.follow.NotificationService`
- Test dosyası: `src/test/java/com/eventify/unit/NotificationServiceTest.java`
- Sınıftaki hazırlık: Bildirim ve takip depoları taklit edilir. Saat 24 Aralık 2026 12:00 olarak sabittir. 9 numaralı "Trabzon Rock Gecesi" etkinliği 3 numaralı "Gri Kuşlar" sanatçısına ve 4 numaralı "Konser" kategorisine aittir. Müşteriler Ayşe (`ayse@eventify.local`) ve Can (`can@eventify.local`). `captureSaved()` toplu kaydedilen bildirimleri yakalar.

## Senaryo

- **Given** Ayşe hem Gri Kuşlar'ı hem Konser kategorisini, Can yalnızca Konser kategorisini takip ediyor
- **When** `notifyFollowers(event)` çağrılır
- **Then**
  - 2 döner
  - Ayşe'ye sanatçı mesajı ("Takip ettiğin Gri Kuşlar için yeni etkinlik: Trabzon Rock Gecesi"), Can'a kategori mesajı ("Takip ettiğin Konser kategorisinde yeni etkinlik: Trabzon Rock Gecesi") gider
  - bildirimler okunmamış ve sabit saatle kaydedilir

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Sanatçıyı ve kategoriyi birlikte takip eden müşteriye tek bildirim gider")` ve `@Tag("F-18")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`NotificationServiceTest` sınıfına eklenecek tek bir `notifyFollowers_sendsOneNotificationPerCustomer` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=NotificationServiceTest#notifyFollowers_sendsOneNotificationPerCustomer` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
