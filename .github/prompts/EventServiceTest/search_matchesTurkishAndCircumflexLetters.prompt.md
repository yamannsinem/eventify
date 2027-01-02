---
description: "F-06 · Arama Türkçe harfleri ve şapkalı harfleri (â, î, û) düz harf gibi eşleştirir"
---

# EventServiceTest · search_matchesTurkishAndCircumflexLetters

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`EventServiceTest` sınıfına `search_matchesTurkishAndCircumflexLetters` adlı parametreli test metodunu yaz. Test şunu doğrular: **Arama Türkçe harfleri ve şapkalı harfleri (â, î, û) düz harf gibi eşleştirir**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.EventService`
- Test dosyası: `src/test/java/com/eventify/unit/EventServiceTest.java`
- Sınıftaki hazırlık: Etkinlik, kategori, sanatçı, mekan, kullanıcı ve bilet depoları taklit edilir. Saat 22 Aralık 2026 Salı 12:00 olarak sabittir. `event(ad, sanatçı, mekan, zaman, fiyat)` yardımcısı İstanbul'daki bir mekanda, "Konser" kategorisinde etkinlik üretir.

## Senaryo

- **Given** adı parametredeki başlık (örneğin "Kâğıt Ev", "Millî Parklar Sergisi", "Mahkûm", "Işık Gösterisi") olan etkinlik ve "Başka Etkinlik"
- **When** parametredeki düz harfli metinle (örneğin "kagit", "milli", "mahkum", "ISIK") arama yapılır
- **Then**
  - yalnızca o başlıklı etkinlik döner; ç, ğ, ı, ö, ş, ü ile â, î, û düz harf gibi eşleşir

## Test verisi

```java
@CsvSource({
        "kagit, Kâğıt Ev",
        "hikaye, Hikâye Gecesi",
        "milli, Millî Parklar Sergisi",
        "mahkum, Mahkûm",
        "cocuk, Çocuk Tiyatrosu",
        "ozel, Özel Gösterim",
        "sarki, Şarkılar",
        "gunes, Güneş Festivali",
        "ISIK, Işık Gösterisi"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Arama Türkçe harfleri ve şapkalı harfleri (â, î, û) düz harf gibi eşleştirir")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`EventServiceTest` sınıfına eklenecek tek bir `search_matchesTurkishAndCircumflexLetters` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=EventServiceTest#search_matchesTurkishAndCircumflexLetters` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
