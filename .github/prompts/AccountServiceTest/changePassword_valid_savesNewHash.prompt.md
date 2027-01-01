---
description: "F-04 · F-04: Mevcut şifre doğruysa yeni şifre kaydedilir"
---

# AccountServiceTest · changePassword_valid_savesNewHash

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AccountServiceTest` sınıfına `changePassword_valid_savesNewHash` adlı test metodunu yaz. Test şunu doğrular: **F-04: Mevcut şifre doğruysa yeni şifre kaydedilir**

## Bağlam

- **F-04 · Şifre değiştirme:** Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.AccountService`
- Test dosyası: `src/test/java/com/eventify/unit/AccountServiceTest.java`
- Sınıftaki hazırlık: `UserRepository` ve `PasswordEncoder` taklit edilir, servis `@InjectMocks` ile kurulur. `ayse@mail.com` adresli "Ayşe Yılmaz" kullanıcısı (şifre özeti `ESKI_HASH`) depodan döner.

## Senaryo

- **Given** mevcut şifre "Eski1234" özetle eşleşiyor, "Yeni5678" için kodlayıcı `YENI_HASH` döner
- **When** `changePassword` mevcut "Eski1234", yeni ve tekrar "Yeni5678" ile çağrılır
- **Then**
  - kullanıcının şifre özeti `YENI_HASH` olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("F-04: Mevcut şifre doğruysa yeni şifre kaydedilir")` ve `@Tag("F-04")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AccountServiceTest` sınıfına eklenecek tek bir `changePassword_valid_savesNewHash` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AccountServiceTest#changePassword_valid_savesNewHash` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
