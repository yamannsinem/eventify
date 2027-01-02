---
description: "F-23 · Koltuk açılınca listedeki herkese bildirim gider ve liste temizlenir"
---

# WaitlistServiceTest · seatReleased_notifiesEveryoneOnList_andClearsIt

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`WaitlistServiceTest` sınıfına `seatReleased_notifiesEveryoneOnList_andClearsIt` adlı test metodunu yaz. Test şunu doğrular: **Koltuk açılınca listedeki herkese bildirim gider ve liste temizlenir**

## Bağlam

- **F-23 · Bekleme listesi:** Müşteri tükenen ve henüz başlamamış etkinlikte bekleme listesine girer. Boş koltuk varken ya da satış kapanmışken giremez, ikinci kez girse de tek kayıt olur. Bir bilet iptal edilince listedeki herkese "koltuk açıldı" bildirimi gider ve etkinliğin listesi boşalır. Müşteri listeden çıkabilir, bekleme listeleri Takip ettiklerim sayfasında görünür. Organizatör ve admin listeye giremez.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.follow.WaitlistService`
- Test dosyası: `src/test/java/com/eventify/unit/WaitlistServiceTest.java`
- Sınıftaki hazırlık: `WaitlistRepository`, `EventRepository`, `UserRepository`, `NotificationRepository` ve `TicketService` taklit edilir. Saat 2 Ocak 2027 12:00 (İstanbul) olarak sabittir. Müşteri Deniz Kaya (`deniz@mail.com`) ve İstanbul'daki 1 x 2 koltuklu "Kulis Sahne"de 5 gün sonraki, id'si 9 olan 1200 TL'lik "Kulis Gecesi" etkinliği depodan döner.

## Senaryo

- **Given** Kulis Gecesi'nin listesinde önce Deniz, sonra Ali Demir var; 10 numaralı etkinliğin listesi boş
- **When** 9 ve 10 numaralı etkinlikler için `SeatReleasedEvent` işlenir
- **Then**
  - 9 için 2 döner ve Deniz ile Ali'ye bu sırayla bildirim kaydedilir
  - bildirim "Kulis Gecesi etkinliğinde koltuk açıldı" içerir
  - listedeki kayıtlar silinir
  - 10 için 0 döner

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Koltuk açılınca listedeki herkese bildirim gider ve liste temizlenir")` ve `@Tag("F-23")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`WaitlistServiceTest` sınıfına eklenecek tek bir `seatReleased_notifiesEveryoneOnList_andClearsIt` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=WaitlistServiceTest#seatReleased_notifiesEveryoneOnList_andClearsIt` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
