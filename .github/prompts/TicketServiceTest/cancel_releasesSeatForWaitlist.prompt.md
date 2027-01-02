---
description: "F-14, F-23, G-04 · İptal edilen bilet koltuğu bekleme listesine açar, iptal edilemeyen bilette haber gitmez; başkasının bileti iptal edilemez"
---

# TicketServiceTest · cancel_releasesSeatForWaitlist

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`TicketServiceTest` sınıfına `cancel_releasesSeatForWaitlist` adlı test metodunu yaz. Test şunu doğrular: **İptal edilen bilet koltuğu bekleme listesine açar, iptal edilemeyen bilette haber gitmez; başkasının bileti iptal edilemez**

## Bağlam

- **F-14 · Biletlerim ve iptal:** Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır.
- **F-23 · Bekleme listesi:** Müşteri tükenen ve henüz başlamamış etkinlikte bekleme listesine girer. Boş koltuk varken ya da satış kapanmışken giremez, ikinci kez girse de tek kayıt olur. Bir bilet iptal edilince listedeki herkese "koltuk açıldı" bildirimi gider ve etkinliğin listesi boşalır. Müşteri listeden çıkabilir, bekleme listeleri Takip ettiklerim sayfasında görünür. Organizatör ve admin listeye giremez.
- **G-04 · Güvenlik:** Kullanıcı başkasına ait bilet, etkinlik veya bildirim üzerinde işlem yapamaz (403).
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ticket.TicketService`
- Test dosyası: `src/test/java/com/eventify/unit/TicketServiceTest.java`
- Sınıftaki hazırlık: Bilet, etkinlik ve kullanıcı depoları taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir. 1 numaralı etkinlik 3 gün sonra, 300 TL, 5 sıra x 10 koltuklu bir salondadır. Müşteri `musteri@eventify.local`. `saveAllAndFlush` verilen biletleri geri döner.

## Senaryo

- **Given** müşterinin Hamlet için ödenmiş B2 bileti (8 numara) var, etkinliğe 3 gün var
- **When** önce başka bir müşteri bileti iptal etmeye çalışır; sonra bilet sahibi iptal eder; en son aynı bileti bir daha iptal etmeye çalışır
- **Then**
  - başkası için `AccessDeniedException` fırlatılır ve olay yayınlanmaz
  - sahibinin iptalinde `SeatReleasedEvent(1)` yayınlanır
  - ikinci iptalde `TicketException` fırlatılır, olay toplamda bir kez yayınlanmış olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("İptal edilen bilet koltuğu bekleme listesine açar, iptal edilemeyen bilette haber gitmez; başkasının bileti iptal edilemez")` ve `@Tag("F-14")` `@Tag("F-23")` `@Tag("G-04")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`TicketServiceTest` sınıfına eklenecek tek bir `cancel_releasesSeatForWaitlist` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=TicketServiceTest#cancel_releasesSeatForWaitlist` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
