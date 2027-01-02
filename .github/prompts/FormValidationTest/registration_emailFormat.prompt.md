---
description: "F-01 · Kayıt formu: e-posta boş olamaz ve geçerli biçimde olmalı"
---

# FormValidationTest · registration_emailFormat

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FormValidationTest` sınıfına `registration_emailFormat` adlı parametreli test metodunu yaz. Test şunu doğrular: **Kayıt formu: e-posta boş olamaz ve geçerli biçimde olmalı**

## Bağlam

- **F-01 · Kayıt olma:** Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. KVKK aydınlatma metninin okunduğu onaylanmadan kayıt yapılmaz. Yeni hesap müşteri rolüyle açılır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/10-testing.md](../../../docs/prompts/10-testing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Kayıt, etkinlik, mekan, iletişim, organizatör başvurusu ve profil formlarındaki Bean Validation kısıtları`
- Test dosyası: `src/test/java/com/eventify/unit/FormValidationTest.java`
- Sınıftaki hazırlık: Spring bağlamı açılmaz, taklit nesne yoktur. Sınıf başında `Validation.buildDefaultValidatorFactory()` ile gerçek bir `Validator` kurulur ve sınıf sonunda kapatılır. Her satırda yalnızca test edilen alan `validateProperty` ile doğrulanır.

## Senaryo

- **Given** kayıt formunda e-posta parametredeki değerdir
- **When** `email` alanı doğrulanır
- **Then**
  - "ayse@mail.com" ve "ayse.yilmaz@eventify.com.tr" kabul edilir
  - "ayse.mail.com", "ayse@" ve boş değer reddedilir

## Test verisi

```java
@CsvSource({
        "ayse@mail.com, true",
        "ayse.yilmaz@eventify.com.tr, true",
        "ayse.mail.com, false",
        "ayse@, false",
        "'', false"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Kayıt formu: e-posta boş olamaz ve geçerli biçimde olmalı")` ve `@Tag("F-01")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FormValidationTest` sınıfına eklenecek tek bir `registration_emailFormat` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FormValidationTest#registration_emailFormat` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
