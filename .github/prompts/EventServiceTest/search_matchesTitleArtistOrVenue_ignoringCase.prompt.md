---
description: "F-06 · Arama metni etkinlik adı, sanatçı, mekan, şehir veya kategoride büyük küçük harf ve Türkçe karakter fark etmeden aranır"
---

# EventServiceTest · search_matchesTitleArtistOrVenue_ignoringCase

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`EventServiceTest` sınıfına `search_matchesTitleArtistOrVenue_ignoringCase` adlı test metodunu yaz. Test şunu doğrular: **Arama metni etkinlik adı, sanatçı, mekan, şehir veya kategoride büyük küçük harf ve Türkçe karakter fark etmeden aranır**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.EventService`
- Test dosyası: `src/test/java/com/eventify/unit/EventServiceTest.java`
- Sınıftaki hazırlık: Etkinlik, kategori, sanatçı, mekan, kullanıcı ve bilet depoları taklit edilir. Saat 22 Aralık 2026 Salı 12:00 olarak sabittir. `event(ad, sanatçı, mekan, zaman, fiyat)` yardımcısı İstanbul'daki bir mekanda, "Konser" kategorisinde etkinlik üretir.

## Senaryo

- **Given** yaklaşan iki etkinlik: "Gece Yarısı Caz" (Caz Orkestrası, Liman Sahnesi) ve "Hamlet" (Kent Tiyatrosu, Gar Sahnesi)
- **When** arama metni sırayla "KENT", "gar", "yarısı", "gece yarisi", "CAZ ORKESTRASI", "İSTANBUL" ve "konser" olur
- **Then**
  - sanatçıya ve mekana göre "Hamlet" bulunur
  - Türkçe karakter olmadan yazılan "gece yarisi" ve büyük harfle yazılan "CAZ ORKESTRASI" da Gece Yarısı Caz'ı bulur
  - şehre ve kategoriye göre 2 sonuç döner

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Arama metni etkinlik adı, sanatçı, mekan, şehir veya kategoride büyük küçük harf ve Türkçe karakter fark etmeden aranır")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`EventServiceTest` sınıfına eklenecek tek bir `search_matchesTitleArtistOrVenue_ignoringCase` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=EventServiceTest#search_matchesTitleArtistOrVenue_ignoringCase` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
