---
description: "F-06 · Tarih filtresi gün aralığına çevrilir: bugün, yarın, hafta sonu, bu hafta, bu ay, gelecek ay (bugün 22 Aralık 2026 Salı)"
---

# EventServiceTest · dateWindow_coversEachDateFilter

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`EventServiceTest` sınıfına `dateWindow_coversEachDateFilter` adlı parametreli test metodunu yaz. Test şunu doğrular: **Tarih filtresi gün aralığına çevrilir: bugün, yarın, hafta sonu, bu hafta, bu ay, gelecek ay (bugün 22 Aralık 2026 Salı)**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.EventService`
- Test dosyası: `src/test/java/com/eventify/unit/EventServiceTest.java`
- Sınıftaki hazırlık: Etkinlik, kategori, sanatçı, mekan, kullanıcı ve bilet depoları taklit edilir. Saat 22 Aralık 2026 Salı 12:00 olarak sabittir. `event(ad, sanatçı, mekan, zaman, fiyat)` yardımcısı İstanbul'daki bir mekanda, "Konser" kategorisinde etkinlik üretir.

## Senaryo

- **Given** bugün 22 Aralık 2026 Salı; tarih filtresi parametredeki değer (`today`, `tomorrow`, `weekend`, `week`, `month`, `nextmonth`, boş)
- **When** `EventSpecifications.window(filtre, bugün)` çağrılır
- **Then**
  - dönen aralığın başlangıcı ve bitişi (bitiş dahil değil) satırdaki tarihlerdir
  - `week` için başlangıç yoktur, pazar sonuna kadar sürer
  - boş filtre için iki uç da `null` olur

## Test verisi

```java
@CsvSource({
        "today, 2026-12-22, 2026-12-23",
        "tomorrow, 2026-12-23, 2026-12-24",
        "weekend, 2026-12-26, 2026-12-28",
        "week, , 2026-12-28",
        "month, 2026-12-01, 2027-01-01",
        "nextmonth, 2027-01-01, 2027-02-01",
        "'', , "
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Tarih filtresi gün aralığına çevrilir: bugün, yarın, hafta sonu, bu hafta, bu ay, gelecek ay (bugün 22 Aralık 2026 Salı)")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`EventServiceTest` sınıfına eklenecek tek bir `dateWindow_coversEachDateFilter` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=EventServiceTest#dateWindow_coversEachDateFilter` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
