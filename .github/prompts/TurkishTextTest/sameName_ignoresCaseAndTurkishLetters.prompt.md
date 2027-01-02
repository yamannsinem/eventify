---
description: "F-09 · İki isim büyük küçük harf ve Türkçe karakter farkı gözetilmeden karşılaştırılır"
---

# TurkishTextTest · sameName_ignoresCaseAndTurkishLetters

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`TurkishTextTest` sınıfına `sameName_ignoresCaseAndTurkishLetters` adlı parametreli test metodunu yaz. Test şunu doğrular: **İki isim büyük küçük harf ve Türkçe karakter farkı gözetilmeden karşılaştırılır**

## Bağlam

- **F-09 · Katalog yönetimi:** Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı ya da kategori olamaz (büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır), mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.TurkishText`
- Test dosyası: `src/test/java/com/eventify/unit/TurkishTextTest.java`
- Sınıftaki hazırlık: Taklit nesne yoktur, Spring bağlamı açılmaz. `TurkishText` statik yardımcı metotları doğrudan çağrılır.

## Senaryo

- **Given** iki isim parametredeki değerlerdir (örneğin "Kent Tiyatrosu" ve "KENT TİYATROSU")
- **When** `TurkishText.sameName` çağrılır
- **Then**
  - büyük küçük harf ve Türkçe harf farkı olan çiftler için `true` döner
  - farklı isimde ya da ikinci isim boşken `false` döner

## Test verisi

```java
@CsvSource({
        "Kent Tiyatrosu, KENT TİYATROSU, true",
        "Kent Tiyatrosu, kent tiyatrosu, true",
        "Gri Kuşlar, GRİ KUŞLAR, true",
        "Gri Kuşlar, Gri Kuşlar Orkestrası, false",
        "Kent Tiyatrosu, , false"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("İki isim büyük küçük harf ve Türkçe karakter farkı gözetilmeden karşılaştırılır")` ve `@Tag("F-09")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`TurkishTextTest` sınıfına eklenecek tek bir `sameName_ignoresCaseAndTurkishLetters` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=TurkishTextTest#sameName_ignoresCaseAndTurkishLetters` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
