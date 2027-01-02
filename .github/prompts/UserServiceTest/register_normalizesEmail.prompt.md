---
description: "F-01 · E-posta boşluksuz ve küçük harfli kaydedilir"
---

# UserServiceTest · register_normalizesEmail

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`UserServiceTest` sınıfına `register_normalizesEmail` adlı parametreli test metodunu yaz. Test şunu doğrular: **E-posta boşluksuz ve küçük harfli kaydedilir**

## Bağlam

- **F-01 · Kayıt olma:** Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. KVKK aydınlatma metninin okunduğu onaylanmadan kayıt yapılmaz. Yeni hesap müşteri rolüyle açılır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.UserService`
- Test dosyası: `src/test/java/com/eventify/unit/UserServiceTest.java`
- Sınıftaki hazırlık: `UserRepository` ve `PasswordEncoder` taklit edilir, servis `@InjectMocks` ile kurulur.

## Senaryo

- **Given** parametredeki girilen e-posta (boşluklu ya da büyük harfli) kullanılmıyor
- **When** bu e-postayla kayıt olunur
- **Then**
  - e-posta beklenen biçimde (boşluksuz, küçük harf) kaydedilir

## Test verisi

```java
@CsvSource({
        "'  Ayse@Mail.com  ', ayse@mail.com",
        "AYSE@MAIL.COM, ayse@mail.com",
        "ayse@mail.com, ayse@mail.com"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("E-posta boşluksuz ve küçük harfli kaydedilir")` ve `@Tag("F-01")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`UserServiceTest` sınıfına eklenecek tek bir `register_normalizesEmail` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=UserServiceTest#register_normalizesEmail` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
