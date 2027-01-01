# Modül · Kullanıcı yönetimi

## Amaç

Ziyaretçinin hesap açması, giriş ve çıkış yapması, giriş yapmış her kullanıcının profilini ve şifresini yönetmesi. Kimlik doğrulamanın ayrıntıları [06-authentication-authorization.md](../06-authentication-authorization.md) içindedir.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-01 | Kayıt olma | Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. Yeni hesap müşteri rolüyle açılır. |
| F-02 | Giriş ve çıkış | E-posta ve şifreyle giriş yapılır. Yanlış şifrede hata gösterilir. Kilitli hesap giriş yapamaz. |
| F-03 | Profil güncelleme | Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir. |
| F-04 | Şifre değiştirme | Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli. |
| G-01 | Şifreler BCrypt ile saklanır. | Şifreler BCrypt ile saklanır. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Kayıt formunda ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir; şifreler eşleşmezse kayıt yapılmaz.
- E-posta boşlukları silinip küçük harfe çevrilerek saklanır; aynı e-postayla ikinci hesap açılamaz (büyük küçük harf fark etmez).
- Yeni hesap her zaman `USER` rolüyle açılır, şifre BCrypt özetiyle saklanır.
- Kilitli hesap doğru şifreyle de giriş yapamaz.
- Profilde başka bir hesabın e-postasına geçilemez; e-posta değişirse kullanıcı yeniden giriş yapar.
- Şifre değiştirmek için mevcut şifre doğru girilmeli, yeni şifre eskisinden farklı olmalı ve tekrarıyla eşleşmelidir.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /`, `/events`, `/events/{id}`, `/artists/{id}`, `/destek`, `/iletisim`, `/login`, `/register` | Herkes | `200` |
| `POST /register` (`fullName`, `email`, `password`, `confirmPassword`) | Ziyaretçi | Başarılı: `302 /login?registered`. Hatalı veya kullanılan e-posta: `200` |
| `GET /me`, `/me/profile`, `/me/password` | Giriş yapmış herkes | `200` |
| `POST /me/password` (`currentPassword`, `newPassword`, `confirmNewPassword`) | Giriş yapmış herkes | Başarılı: `302 /me/password`. Yanlış mevcut şifre: `200` |

## Sayfalar

`templates/auth/login.html`, `templates/auth/register.html`, `templates/user/dashboard.html`, `templates/user/profile.html`, `templates/user/password.html`

## Sınıflar

Paket: `com.eventify.user`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `User` |
| Repository | `UserRepository` |
| Servis | `AccountService`, `CustomUserDetailsService`, `UserService` |
| Controller | `AccountController`, `AuthController` |
| Form ve veri nesnesi | `PasswordChangeRequest`, `ProfileUpdateRequest`, `RegistrationRequest` |
| İstisna | `EmailAlreadyUsedException`, `InvalidCurrentPasswordException`, `PasswordMismatchException`, `SamePasswordException`, `UserNotFoundException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (10)

- [`AccountServiceTest.updateProfile_changesName`](../../.github/prompts/AccountServiceTest/updateProfile_changesName.prompt.md) · F-03 · F-03: Ad soyad güncellenir
- [`AccountServiceTest.updateProfile_emailTaken_throws`](../../.github/prompts/AccountServiceTest/updateProfile_emailTaken_throws.prompt.md) · F-03 · BR-10: Başka hesabın e-postasına geçilemez
- [`AccountServiceTest.changePassword_valid_savesNewHash`](../../.github/prompts/AccountServiceTest/changePassword_valid_savesNewHash.prompt.md) · F-04 · F-04: Mevcut şifre doğruysa yeni şifre kaydedilir
- [`AccountServiceTest.changePassword_wrongCurrent_throws`](../../.github/prompts/AccountServiceTest/changePassword_wrongCurrent_throws.prompt.md) · F-04 · F-04: Mevcut şifre yanlışsa şifre değişmez
- [`CustomUserDetailsServiceTest.loadUser_lockedAccount_isLocked`](../../.github/prompts/CustomUserDetailsServiceTest/loadUser_lockedAccount_isLocked.prompt.md) · F-02 · BR-09: Kilitli hesap kilitli olarak işaretlenir
- [`CustomUserDetailsServiceTest.loadUser_unknownEmail_throws`](../../.github/prompts/CustomUserDetailsServiceTest/loadUser_unknownEmail_throws.prompt.md) · F-02 · Kayıtlı olmayan e-postada hata fırlatılır
- [`UserServiceTest.register_validRequest_savesUser`](../../.github/prompts/UserServiceTest/register_validRequest_savesUser.prompt.md) · F-01, G-01 · Geçerli kayıt USER rolünde ve hash'lenmiş şifreyle kaydedilir
- [`UserServiceTest.register_normalizesEmail`](../../.github/prompts/UserServiceTest/register_normalizesEmail.prompt.md) · F-01 · E-posta boşluksuz ve küçük harfli kaydedilir
- [`UserServiceTest.register_duplicateEmail_throws`](../../.github/prompts/UserServiceTest/register_duplicateEmail_throws.prompt.md) · F-01 · BR-10: Aynı e-postayla ikinci hesap açılamaz
- [`UserServiceTest.register_passwordMismatch_throws`](../../.github/prompts/UserServiceTest/register_passwordMismatch_throws.prompt.md) · F-01 · Şifre ve tekrarı eşleşmezse kayıt yapılmaz

**Entegrasyon** (8)

- [`AccountFlowIT.updateProfile_changesName`](../../.github/prompts/AccountFlowIT/updateProfile_changesName.prompt.md) · F-03 · F-03: Ad soyad güncellenir ve veritabanına yazılır
- [`AccountFlowIT.changePassword_success`](../../.github/prompts/AccountFlowIT/changePassword_success.prompt.md) · F-04 · F-04: Mevcut şifre doğruysa şifre değişir
- [`AccountFlowIT.changePassword_wrongCurrentPassword`](../../.github/prompts/AccountFlowIT/changePassword_wrongCurrentPassword.prompt.md) · F-04 · F-04: Mevcut şifre yanlışsa hata gösterilir, şifre değişmez
- [`AuthFlowIT.register_success`](../../.github/prompts/AuthFlowIT/register_success.prompt.md) · F-01, G-01 · F-01: Başarılı kayıt sonrası login sayfasına yönlendirilir, şifre hash'li saklanır
- [`AuthFlowIT.register_duplicateEmail_showsError`](../../.github/prompts/AuthFlowIT/register_duplicateEmail_showsError.prompt.md) · F-01 · BR-10: Kayıtlı e-postayla kayıt olunamaz, formda hata gösterilir
- [`AuthFlowIT.login_correctPassword`](../../.github/prompts/AuthFlowIT/login_correctPassword.prompt.md) · F-02 · F-02: Doğru şifreyle giriş yapılır ve ana sayfaya dönülür
- [`AuthFlowIT.login_wrongPassword`](../../.github/prompts/AuthFlowIT/login_wrongPassword.prompt.md) · F-02 · F-02: Yanlış şifreyle giriş yapılamaz
- [`AuthFlowIT.login_lockedAccount`](../../.github/prompts/AuthFlowIT/login_lockedAccount.prompt.md) · F-02 · BR-09: Kilitli hesap doğru şifreyle bile giriş yapamaz

**Uçtan uca** (4)

- [`AccountJourneyE2E.customer_changesPassword_andLogsInWithNewOne`](../../.github/prompts/AccountJourneyE2E/customer_changesPassword_andLogsInWithNewOne.prompt.md) · F-04 · Müşteri Hesabım sayfasından şifresini değiştirir ve yeni şifresiyle giriş yapar
- [`AdminJourneyE2E.admin_locksUser_thenUserCannotLogin`](../../.github/prompts/AdminJourneyE2E/admin_locksUser_thenUserCannotLogin.prompt.md) · F-05, F-02 · Admin bir kullanıcıyı kilitler, kilitli kullanıcı giriş yapamaz
- [`AuthJourneyE2E.register_thenLogin_showsNameInMenu`](../../.github/prompts/AuthJourneyE2E/register_thenLogin_showsNameInMenu.prompt.md) · F-01, F-02 · Kullanıcı kayıt olur, giriş yapar ve adı sağ üstteki menüde görünür
- [`AuthJourneyE2E.wrongPassword_showsError`](../../.github/prompts/AuthJourneyE2E/wrongPassword_showsError.prompt.md) · F-02 · Yanlış şifreyle giriş yapılamaz ve hata mesajı görünür

## İlgili prompt

[prompts/04-user-management.md](../prompts/04-user-management.md)
