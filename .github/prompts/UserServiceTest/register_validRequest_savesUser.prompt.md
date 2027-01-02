---
description: "F-01, G-01 · Geçerli kayıt USER rolünde ve hash'lenmiş şifreyle kaydedilir"
---

# UserServiceTest · register_validRequest_savesUser

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`UserServiceTest` sınıfına `register_validRequest_savesUser` adlı test metodunu yaz. Test şunu doğrular: **Geçerli kayıt USER rolünde ve hash'lenmiş şifreyle kaydedilir**

## Bağlam

- **F-01 · Kayıt olma:** Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. KVKK aydınlatma metninin okunduğu onaylanmadan kayıt yapılmaz. Yeni hesap müşteri rolüyle açılır.
- **G-01 · Güvenlik:** Şifreler BCrypt ile saklanır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.UserService`
- Test dosyası: `src/test/java/com/eventify/unit/UserServiceTest.java`
- Sınıftaki hazırlık: `UserRepository` ve `PasswordEncoder` taklit edilir, servis `@InjectMocks` ile kurulur.

## Senaryo

- **Given** `ayse@mail.com` kullanılmıyor, "Sifre1234" için kodlayıcı `HASH` döner
- **When** geçerli bir `RegistrationRequest` ile `register` çağrılır
- **Then**
  - kaydedilen kullanıcının e-postası "ayse@mail.com", şifre özeti `HASH`, rolü `USER` olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Geçerli kayıt USER rolünde ve hash'lenmiş şifreyle kaydedilir")` ve `@Tag("F-01")` `@Tag("G-01")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`UserServiceTest` sınıfına eklenecek tek bir `register_validRequest_savesUser` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=UserServiceTest#register_validRequest_savesUser` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
