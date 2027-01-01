---
description: "F-03 · BR-10: Başka hesabın e-postasına geçilemez"
---

# AccountServiceTest · updateProfile_emailTaken_throws

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AccountServiceTest` sınıfına `updateProfile_emailTaken_throws` adlı test metodunu yaz. Test şunu doğrular: **BR-10: Başka hesabın e-postasına geçilemez**

## Bağlam

- **F-03 · Profil güncelleme:** Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.AccountService`
- Test dosyası: `src/test/java/com/eventify/unit/AccountServiceTest.java`
- Sınıftaki hazırlık: `UserRepository` ve `PasswordEncoder` taklit edilir, servis `@InjectMocks` ile kurulur. `ayse@mail.com` adresli "Ayşe Yılmaz" kullanıcısı (şifre özeti `ESKI_HASH`) depodan döner.

## Senaryo

- **Given** `ali@mail.com` adresi başka bir hesapta kullanılıyor (`existsByEmailIgnoreCase` true döner)
- **When** Ayşe e-postasını `ali@mail.com` yapmak ister
- **Then**
  - `EmailAlreadyUsedException` fırlatılır
  - `save` hiç çağrılmaz

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("BR-10: Başka hesabın e-postasına geçilemez")` ve `@Tag("F-03")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AccountServiceTest` sınıfına eklenecek tek bir `updateProfile_emailTaken_throws` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AccountServiceTest#updateProfile_emailTaken_throws` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
