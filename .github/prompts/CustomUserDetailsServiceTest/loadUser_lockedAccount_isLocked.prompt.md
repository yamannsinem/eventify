---
description: "F-02 · BR-09: Kilitli hesap kilitli olarak işaretlenir"
---

# CustomUserDetailsServiceTest · loadUser_lockedAccount_isLocked

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`CustomUserDetailsServiceTest` sınıfına `loadUser_lockedAccount_isLocked` adlı test metodunu yaz. Test şunu doğrular: **BR-09: Kilitli hesap kilitli olarak işaretlenir**

## Bağlam

- **F-02 · Giriş ve çıkış:** E-posta ve şifreyle giriş yapılır. Yanlış şifrede hata gösterilir. Kilitli hesap giriş yapamaz.
- Modül belgesi: [docs/modules/role-management.md](../../../docs/modules/role-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.CustomUserDetailsService`
- Test dosyası: `src/test/java/com/eventify/unit/CustomUserDetailsServiceTest.java`
- Sınıftaki hazırlık: `UserRepository` taklit edilir, servis `@InjectMocks` ile kurulur.

## Senaryo

- **Given** `ali@mail.com` hesabı kilitli
- **When** bu hesap yüklenir
- **Then**
  - `isAccountNonLocked()` false döner

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("BR-09: Kilitli hesap kilitli olarak işaretlenir")` ve `@Tag("F-02")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`CustomUserDetailsServiceTest` sınıfına eklenecek tek bir `loadUser_lockedAccount_isLocked` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=CustomUserDetailsServiceTest#loadUser_lockedAccount_isLocked` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
