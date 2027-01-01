---
description: "F-15 · Satış raporu organizatöre yalnızca kendi etkinliklerinin satılan bilet, doluluk ve gelirini gösterir"
---

# TicketServiceTest · salesReport_organizerSeesOnlyOwnEvents

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`TicketServiceTest` sınıfına `salesReport_organizerSeesOnlyOwnEvents` adlı test metodunu yaz. Test şunu doğrular: **Satış raporu organizatöre yalnızca kendi etkinliklerinin satılan bilet, doluluk ve gelirini gösterir**

## Bağlam

- **F-15 · Satış raporu:** Organizatör kendi etkinliklerinin satılan bilet, doluluk ve gelirini görür. Admin tüm etkinliklerinkini görür.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ticket.TicketService`
- Test dosyası: `src/test/java/com/eventify/unit/TicketServiceTest.java`
- Sınıftaki hazırlık: Bilet, etkinlik ve kullanıcı depoları taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir. 1 numaralı etkinlik 3 gün sonra, 300 TL, 5 sıra x 10 koltuklu bir salondadır. Müşteri `musteri@eventify.local`. `saveAllAndFlush` verilen biletleri geri döner.

## Senaryo

- **Given** 1 numaralı Hamlet etkinliği organizatöre ait, A1 ve A2 koltukları 300 TL'den ödenmiş; salon 5 sıra x 10 koltuk
- **When** `salesReport("org@eventify.local", false)` çağrılır
- **Then**
  - tek satır döner: satılan 2, kapasite 50, gelir 600
  - bütün etkinlikleri getiren `findAllByOrderByStartsAtAsc` çağrılmaz

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Satış raporu organizatöre yalnızca kendi etkinliklerinin satılan bilet, doluluk ve gelirini gösterir")` ve `@Tag("F-15")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`TicketServiceTest` sınıfına eklenecek tek bir `salesReport_organizerSeesOnlyOwnEvents` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=TicketServiceTest#salesReport_organizerSeesOnlyOwnEvents` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
