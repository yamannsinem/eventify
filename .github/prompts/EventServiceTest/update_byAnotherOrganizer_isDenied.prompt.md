---
description: "F-08, G-04 · Organizatör başka organizatörün etkinliğini güncelleyemez"
---

# EventServiceTest · update_byAnotherOrganizer_isDenied

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`EventServiceTest` sınıfına `update_byAnotherOrganizer_isDenied` adlı test metodunu yaz. Test şunu doğrular: **Organizatör başka organizatörün etkinliğini güncelleyemez**

## Bağlam

- **F-08 · Etkinlik yönetimi:** Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. Bileti satılmış etkinlik silinemez.
- **G-04 · Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.:** Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/06-event-catalog.md](../../../docs/prompts/06-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.EventService`
- Test dosyası: `src/test/java/com/eventify/unit/EventServiceTest.java`
- Sınıftaki hazırlık: Etkinlik, kategori, sanatçı, mekan, kullanıcı ve bilet depoları ile `AuditService` taklit edilir. Saat 22 Aralık 2026 Salı 12:00 olarak sabittir. `event(ad, sanatçı, mekan, zaman, fiyat)` yardımcısı İstanbul'daki bir mekanda, "Konser" kategorisinde etkinlik üretir.

## Senaryo

- **Given** 5 numaralı etkinlik başka bir organizatöre ait
- **When** `baska@eventify.local` organizatörü admin olmadan `update` çağırır
- **Then**
  - `EventAccessDeniedException` fırlatılır
  - `save` çağrılmaz

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Organizatör başka organizatörün etkinliğini güncelleyemez")` ve `@Tag("F-08")` `@Tag("G-04")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`EventServiceTest` sınıfına eklenecek tek bir `update_byAnotherOrganizer_isDenied` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=EventServiceTest#update_byAnotherOrganizer_isDenied` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
