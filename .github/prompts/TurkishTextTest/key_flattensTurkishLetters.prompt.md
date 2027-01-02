---
description: "F-06, F-09 · Arama ve isim karşılaştırma anahtarı Türkçe harfleri, şapkalı harfleri ve büyük harfleri düz küçük harfe çevirir"
---

# TurkishTextTest · key_flattensTurkishLetters

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`TurkishTextTest` sınıfına `key_flattensTurkishLetters` adlı parametreli test metodunu yaz. Test şunu doğrular: **Arama ve isim karşılaştırma anahtarı Türkçe harfleri, şapkalı harfleri ve büyük harfleri düz küçük harfe çevirir**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur.
- **F-09 · Katalog yönetimi:** Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı ya da kategori olamaz (büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır), mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.TurkishText`
- Test dosyası: `src/test/java/com/eventify/unit/TurkishTextTest.java`
- Sınıftaki hazırlık: Taklit nesne yoktur, Spring bağlamı açılmaz. `TurkishText` statik yardımcı metotları doğrudan çağrılır.

## Senaryo

- **Given** parametredeki metin (örneğin "Kâğıt Ev", "ÇOCUK TİYATROSU", "IŞIK GÖSTERİSİ", "  Şarkılar  ")
- **When** `TurkishText.key` çağrılır
- **Then**
  - sonuç satırdaki düz küçük harfli metindir: ç, ğ, ı, ö, ş, ü ve â, î, û düz harfe döner, büyük I ve İ "i" olur, baştaki ve sondaki boşluk silinir

## Test verisi

```java
@CsvSource({
        "Kâğıt Ev, kagit ev",
        "Millî Parklar, milli parklar",
        "Mahkûm, mahkum",
        "ÇOCUK TİYATROSU, cocuk tiyatrosu",
        "IŞIK GÖSTERİSİ, isik gosterisi",
        "  Şarkılar  , sarkilar",
        "İstanbul, istanbul"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Arama ve isim karşılaştırma anahtarı Türkçe harfleri, şapkalı harfleri ve büyük harfleri düz küçük harfe çevirir")` ve `@Tag("F-06")` `@Tag("F-09")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`TurkishTextTest` sınıfına eklenecek tek bir `key_flattensTurkishLetters` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=TurkishTextTest#key_flattensTurkishLetters` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
