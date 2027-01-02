---
description: "F-06 · Tarih aralığı filtresi iki ucu da dahil eder, başlangıç ile bitiş ters girilse de çalışır"
---

# EventServiceTest · search_filtersByDateRange_evenWhenDatesAreSwapped

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`EventServiceTest` sınıfına `search_filtersByDateRange_evenWhenDatesAreSwapped` adlı test metodunu yaz. Test şunu doğrular: **Tarih aralığı filtresi iki ucu da dahil eder, başlangıç ile bitiş ters girilse de çalışır**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.EventService`
- Test dosyası: `src/test/java/com/eventify/unit/EventServiceTest.java`
- Sınıftaki hazırlık: Etkinlik, kategori, sanatçı, mekan, kullanıcı ve bilet depoları taklit edilir. Saat 22 Aralık 2026 Salı 12:00 olarak sabittir. `event(ad, sanatçı, mekan, zaman, fiyat)` yardımcısı İstanbul'daki bir mekanda, "Konser" kategorisinde etkinlik üretir.

## Senaryo

- **Given** aynı altı etkinlik; aralık 26 Aralık cumartesi ile 30 Aralık çarşamba arası
- **When** `when=range` ile önce doğru sırada, sonra başlangıç ve bitiş ters verilerek, en son yalnızca başlangıç (30 Aralık) verilerek aranır
- **Then**
  - doğru sırada "Cumartesi", "Pazar", "Gelecek Hafta" döner (iki uç dahil)
  - ters verilen tarihler aynı sonucu verir
  - yalnızca başlangıç verilince "Gelecek Hafta" ve "Ocak" döner

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Tarih aralığı filtresi iki ucu da dahil eder, başlangıç ile bitiş ters girilse de çalışır")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`EventServiceTest` sınıfına eklenecek tek bir `search_filtersByDateRange_evenWhenDatesAreSwapped` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=EventServiceTest#search_filtersByDateRange_evenWhenDatesAreSwapped` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
