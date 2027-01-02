---
description: "F-01 · Kayıt formu: şifre 8-64 karakter, ad soyad boş olamaz ve en fazla 100 karakter"
---

# FormValidationTest · registration_lengthBoundaries

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FormValidationTest` sınıfına `registration_lengthBoundaries` adlı parametreli test metodunu yaz. Test şunu doğrular: **Kayıt formu: şifre 8-64 karakter, ad soyad boş olamaz ve en fazla 100 karakter**

## Bağlam

- **F-01 · Kayıt olma:** Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. KVKK aydınlatma metninin okunduğu onaylanmadan kayıt yapılmaz. Yeni hesap müşteri rolüyle açılır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/10-testing.md](../../../docs/prompts/10-testing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Kayıt, etkinlik, mekan, iletişim, organizatör başvurusu ve profil formlarındaki Bean Validation kısıtları`
- Test dosyası: `src/test/java/com/eventify/unit/FormValidationTest.java`
- Sınıftaki hazırlık: Spring bağlamı açılmaz, taklit nesne yoktur. Sınıf başında `Validation.buildDefaultValidatorFactory()` ile gerçek bir `Validator` kurulur ve sınıf sonunda kapatılır. Her satırda yalnızca test edilen alan `validateProperty` ile doğrulanır.

## Senaryo

- **Given** kayıt formunda parametredeki alan (`password` ya da `fullName`) parametredeki uzunlukta "a" harflerinden oluşur
- **When** yalnızca o alan doğrulanır
- **Then**
  - şifrede 7 ve 65 karakter reddedilir, 8 ve 64 kabul edilir
  - ad soyadda boş ve 101 karakter reddedilir, 100 kabul edilir

## Test verisi

```java
@CsvSource({
        "password, 7, false",
        "password, 8, true",
        "password, 64, true",
        "password, 65, false",
        "fullName, 0, false",
        "fullName, 100, true",
        "fullName, 101, false"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Kayıt formu: şifre 8-64 karakter, ad soyad boş olamaz ve en fazla 100 karakter")` ve `@Tag("F-01")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FormValidationTest` sınıfına eklenecek tek bir `registration_lengthBoundaries` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FormValidationTest#registration_lengthBoundaries` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
