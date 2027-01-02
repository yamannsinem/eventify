---
description: "F-09 · Mekan formu: 1-26 sıra (A-Z) ve sırada 1-40 koltuk olabilir"
---

# FormValidationTest · venueForm_rowAndSeatBoundaries

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FormValidationTest` sınıfına `venueForm_rowAndSeatBoundaries` adlı parametreli test metodunu yaz. Test şunu doğrular: **Mekan formu: 1-26 sıra (A-Z) ve sırada 1-40 koltuk olabilir**

## Bağlam

- **F-09 · Katalog yönetimi:** Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı ya da kategori olamaz (büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır), mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/10-testing.md](../../../docs/prompts/10-testing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Kayıt, etkinlik, mekan, iletişim, organizatör başvurusu ve profil formlarındaki Bean Validation kısıtları`
- Test dosyası: `src/test/java/com/eventify/unit/FormValidationTest.java`
- Sınıftaki hazırlık: Spring bağlamı açılmaz, taklit nesne yoktur. Sınıf başında `Validation.buildDefaultValidatorFactory()` ile gerçek bir `Validator` kurulur ve sınıf sonunda kapatılır. Her satırda yalnızca test edilen alan `validateProperty` ile doğrulanır.

## Senaryo

- **Given** mekan formunda parametredeki alan (`rowCount` ya da `seatsPerRow`) parametredeki değerdir
- **When** yalnızca o alan doğrulanır
- **Then**
  - sırada 0 ve 27 reddedilir, 1 ve 26 kabul edilir
  - koltukta 0 ve 41 reddedilir, 1 ve 40 kabul edilir

## Test verisi

```java
@CsvSource({
        "rowCount, 0, false",
        "rowCount, 1, true",
        "rowCount, 26, true",
        "rowCount, 27, false",
        "seatsPerRow, 0, false",
        "seatsPerRow, 1, true",
        "seatsPerRow, 40, true",
        "seatsPerRow, 41, false"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Mekan formu: 1-26 sıra (A-Z) ve sırada 1-40 koltuk olabilir")` ve `@Tag("F-09")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FormValidationTest` sınıfına eklenecek tek bir `venueForm_rowAndSeatBoundaries` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FormValidationTest#venueForm_rowAndSeatBoundaries` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
