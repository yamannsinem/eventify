---
description: "D-01 · İletişim formu: mesaj 10 ile 2000 karakter arasında olmalı"
---

# FormValidationTest · contact_messageLengthBoundaries

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FormValidationTest` sınıfına `contact_messageLengthBoundaries` adlı parametreli test metodunu yaz. Test şunu doğrular: **İletişim formu: mesaj 10 ile 2000 karakter arasında olmalı**

## Bağlam

- **D-01 · İletişim formu:** Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Gönderilince form yerine "Mesajın iletildi" onay paneli çıkar. Admin mesajları okur ve okundu olarak işaretler.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/10-testing.md](../../../docs/prompts/10-testing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Kayıt, etkinlik, mekan, iletişim, organizatör başvurusu ve profil formlarındaki Bean Validation kısıtları`
- Test dosyası: `src/test/java/com/eventify/unit/FormValidationTest.java`
- Sınıftaki hazırlık: Spring bağlamı açılmaz, taklit nesne yoktur. Sınıf başında `Validation.buildDefaultValidatorFactory()` ile gerçek bir `Validator` kurulur ve sınıf sonunda kapatılır. Her satırda yalnızca test edilen alan `validateProperty` ile doğrulanır.

## Senaryo

- **Given** iletişim formunda mesaj parametredeki uzunluktadır
- **When** `message` alanı doğrulanır
- **Then**
  - 9 ve 2001 karakter reddedilir
  - 10 ve 2000 karakter kabul edilir

## Test verisi

```java
@CsvSource({
        "9, false",
        "10, true",
        "2000, true",
        "2001, false"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("İletişim formu: mesaj 10 ile 2000 karakter arasında olmalı")` ve `@Tag("D-01")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FormValidationTest` sınıfına eklenecek tek bir `contact_messageLengthBoundaries` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FormValidationTest#contact_messageLengthBoundaries` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
