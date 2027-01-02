---
description: "F-21, F-22 · Telefon 05xx xxx xx xx biçiminde olmalı; başvuruda zorunlu, profilde boş bırakılabilir"
---

# FormValidationTest · phoneFormats_forApplicationAndProfile

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`FormValidationTest` sınıfına `phoneFormats_forApplicationAndProfile` adlı parametreli test metodunu yaz. Test şunu doğrular: **Telefon 05xx xxx xx xx biçiminde olmalı; başvuruda zorunlu, profilde boş bırakılabilir**

## Bağlam

- **F-21 · Organizatör başvurusu:** Müşteri Hesabım sayfasından organizasyon adı, telefon (05xx xxx xx xx), 81 il listesinden il, isteğe bağlı web adresi ve 30-1000 karakterlik açıklamayla organizatör olmak için başvurur. Aynı anda tek bekleyen başvurusu olabilir; organizatör ve admin başvuramaz. Admin onaylarsa kullanıcı organizatör olur ve açık oturumu kapanır. Admin reddederse en az 10 karakterlik gerekçe yazar, müşteri gerekçeyi görür ve yeniden başvurabilir. Sonuçlanmış başvuru yeniden karara bağlanamaz.
- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/10-testing.md](../../../docs/prompts/10-testing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Kayıt, etkinlik, mekan, iletişim, organizatör başvurusu ve profil formlarındaki Bean Validation kısıtları`
- Test dosyası: `src/test/java/com/eventify/unit/FormValidationTest.java`
- Sınıftaki hazırlık: Spring bağlamı açılmaz, taklit nesne yoktur. Sınıf başında `Validation.buildDefaultValidatorFactory()` ile gerçek bir `Validator` kurulur ve sınıf sonunda kapatılır. Her satırda yalnızca test edilen alan `validateProperty` ile doğrulanır.

## Senaryo

- **Given** organizatör başvurusu ve profil formunda telefon parametredeki değerdir
- **When** iki formda da `phone` alanı doğrulanır
- **Then**
  - "0555 123 45 67", "05551234567", "+90 555 123 45 67" ve "5551234567" iki formda da kabul edilir
  - sabit hat, eksik ya da fazla rakamlı numara ve yazı iki formda da reddedilir
  - boş telefon başvuruda reddedilir, profilde kabul edilir

## Test verisi

```java
@CsvSource({
        "0555 123 45 67, true, true",
        "05551234567, true, true",
        "+90 555 123 45 67, true, true",
        "5551234567, true, true",
        "0212 123 45 67, false, false",
        "0555 123 45, false, false",
        "0555 123 45 678, false, false",
        "telefon, false, false",
        "'', false, true"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Telefon 05xx xxx xx xx biçiminde olmalı; başvuruda zorunlu, profilde boş bırakılabilir")` ve `@Tag("F-21")` `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`FormValidationTest` sınıfına eklenecek tek bir `phoneFormats_forApplicationAndProfile` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=FormValidationTest#phoneFormats_forApplicationAndProfile` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
