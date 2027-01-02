---
description: "F-06 · Arama filtreleri birlikte kullanılır: metin, şehir, kategori ve yalnızca ücretsiz"
---

# EventServiceTest · search_combinesTextCityCategoryAndFreeFilters

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`EventServiceTest` sınıfına `search_combinesTextCityCategoryAndFreeFilters` adlı parametreli test metodunu yaz. Test şunu doğrular: **Arama filtreleri birlikte kullanılır: metin, şehir, kategori ve yalnızca ücretsiz**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.EventService`
- Test dosyası: `src/test/java/com/eventify/unit/EventServiceTest.java`
- Sınıftaki hazırlık: Etkinlik, kategori, sanatçı, mekan, kullanıcı ve bilet depoları taklit edilir. Saat 22 Aralık 2026 Salı 12:00 olarak sabittir. `event(ad, sanatçı, mekan, zaman, fiyat)` yardımcısı İstanbul'daki bir mekanda, "Konser" kategorisinde etkinlik üretir.

## Senaryo

- **Given** yaklaşan beş etkinlik: İstanbul'da 450 TL'lik "Rock Gecesi" ve ücretsiz "Akustik Akşam" (Konser), İstanbul'da "Hamlet" ve Ankara'da ücretsiz "Cimri" (Tiyatro), İzmir'de "Caz Gecesi" (Konser)
- **When** parametredeki metin, şehir, kategori ve yalnızca ücretsiz değeriyle arama yapılır (boş değer filtre uygulanmaz)
- **Then**
  - dönen etkinlik sayısı parametredeki beklenen sayıdır
  - şehir ve kategori büyük küçük harf gözetmeden eşleşir

## Test verisi

```java
@CsvSource({
        "'', '', '', false, 5",
        "'', İstanbul, '', false, 3",
        "'', izmir, '', false, 1",
        "'', '', Tiyatro, false, 2",
        "'', İstanbul, Konser, false, 2",
        "'', '', '', true, 2",
        "'', Ankara, '', true, 1",
        "rock, İstanbul, Konser, false, 1",
        "rock, Ankara, '', false, 0",
        "'', Bursa, '', false, 0"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Arama filtreleri birlikte kullanılır: metin, şehir, kategori ve yalnızca ücretsiz")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`EventServiceTest` sınıfına eklenecek tek bir `search_combinesTextCityCategoryAndFreeFilters` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=EventServiceTest#search_combinesTextCityCategoryAndFreeFilters` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
