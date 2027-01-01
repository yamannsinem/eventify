# Modül · Kullanıcı ve roller

## Amaç

Ziyaretçinin hesap açması, giriş ve çıkış yapması, giriş yapmış her kullanıcının profilini ve şifresini yönetmesi; üç rolün (müşteri, organizatör, admin) adres düzeyindeki yetkileri, rol panelleri ve adminin kullanıcıların rolünü değiştirip hesaplarını kilitlemesi. Kimlik doğrulamanın ayrıntıları [06-authentication-authorization.md](../06-authentication-authorization.md) belgesindedir.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-01 | Kayıt olma | Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. Yeni hesap müşteri rolüyle açılır. |
| F-02 | Giriş ve çıkış | E-posta ve şifreyle giriş yapılır. Yanlış şifrede hata gösterilir. Kilitli hesap giriş yapamaz. |
| F-03 | Profil güncelleme | Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir. |
| F-04 | Şifre değiştirme | Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli. |
| F-05 | Kullanıcı yönetimi | Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez. |
| G-01 | Güvenlik | Şifreler BCrypt ile saklanır. |
| G-02 | Güvenlik | Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir. |
| G-03 | Güvenlik | Bütün POST formları CSRF anahtarı ister, anahtarsız istek 403 döner ve giriş yapmamış kişiye de Türkçe "Erişim engellendi" sayfası gösterilir. |
| G-06 | Güvenlik | Aynı e-postayla üst üste 5 hatalı giriş yapılırsa o e-postayla 15 dakika giriş yapılamaz (`302 /login?blocked`), doğru şifre de kabul edilmez. Başarılı giriş hatalı deneme sayısını sıfırlar. |
| G-07 | Güvenlik | Admin bir kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde o kullanıcının açık oturumları hemen kapanır; kullanıcı bir sonraki istekte `302 /login?expired` alır. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Kayıt formunda ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir; şifreler eşleşmezse kayıt yapılmaz.
- E-posta boşlukları silinip küçük harfe çevrilerek saklanır; aynı e-postayla ikinci hesap açılamaz (büyük küçük harf fark etmez).
- Yeni hesap her zaman `USER` rolüyle açılır, şifre BCrypt özetiyle saklanır.
- Kilitli hesap doğru şifreyle de giriş yapamaz.
- Profilde başka bir hesabın e-postasına geçilemez; e-posta değişirse kullanıcı yeniden giriş yapar.
- Şifre değiştirmek için mevcut şifre doğru girilmeli, yeni şifre eskisinden farklı olmalı ve tekrarıyla eşleşmelidir.
- Roller `USER`, `ORGANIZER`, `ADMIN` değerleridir; Spring Security yetkisi `ROLE_` önekiyle oluşur.
- Admin başka bir kullanıcının rolünü değiştirir, hesabını kilitler ve kilidini açar; kendi rolünü değiştiremez ve kendini kilitleyemez. Tanımsız rol değeri `400` döner.
- Rolü yetmeyen kullanıcı `403`, giriş yapmamış kişi `302 /login` alır. Tam matris `src/test/resources/yetki-matrisi.csv` dosyasındadır.
- Bütün POST formları CSRF anahtarı taşır; anahtarsız istek `403` döner, giriş yapmamış kişi de Türkçe 403 sayfasını görür.
- Aynı e-postayla üst üste 5 hatalı girişten sonra o e-posta 15 dakika giriş yapamaz (`/login?blocked`); başarılı giriş sayacı sıfırlar.
- Admin kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde kullanıcının açık oturumları kapanır, sonraki istekte `/login?expired` adresine yönlenir.
- `/me` giriş yapmış herkese, `/organizer` yalnızca organizatöre, `/admin` yalnızca admine açılır. Kullanıcı menüsündeki linkler role göre değişir; zil ve okunmamış bildirim sayısı `NavigationAdvice` ile her sayfaya eklenir.
- İlk admin ve demo hesaplar `DataInitializer` ile `.env` dosyasındaki şifrelerle oluşturulur.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `POST /login` (`email`, `password`) | Ziyaretçi | Başarılı: `302` önce gidilmek istenen sayfaya ya da `/`. Hatalı şifre veya kilitli hesap: `302 /login?error`. 5 hatalı denemeden sonra: `302 /login?blocked` |
| `POST /register` (`fullName`, `email`, `password`, `confirmPassword`) | Ziyaretçi | Başarılı: `302 /login?registered`. Hatalı veya kullanılan e-posta: `200` |
| `GET /me`, `/me/profile`, `/me/password` | Giriş yapmış herkes | `200` |
| `POST /me/password` (`currentPassword`, `newPassword`, `confirmNewPassword`) | Giriş yapmış herkes | Başarılı: `302 /me/password`. Yanlış mevcut şifre: `200` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales` | Admin | `200`. Diğer roller: `403` |
| `POST /admin/users/{id}/role` (`role`: `ADMIN`, `ORGANIZER`, `USER`) | Admin | `302 /admin/users` |
| `POST /admin/users/{id}/lock`, `/admin/users/{id}/unlock` | Admin | `302 /admin/users` |

## Sayfalar

`templates/auth/login.html`, `templates/auth/register.html`, `templates/user/dashboard.html`, `templates/user/profile.html`, `templates/user/password.html`, `templates/organizer/dashboard.html`, `templates/admin/dashboard.html`, `templates/admin/users.html`, `templates/fragments/layout.html`, `templates/error/403.html`

## Sınıflar

Paket: `com.eventify.common.web`, `com.eventify.config`, `com.eventify.user`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `Role`, `User` |
| Repository | `UserRepository` |
| Servis | `AccountService`, `AdminUserService`, `CustomUserDetailsService`, `LoginAttempts`, `UserService`, `UserSessions` |
| Controller | `AccountController`, `AdminUserController`, `AuthController`, `PageController`, `NavigationAdvice` |
| Form ve veri nesnesi | `PasswordChangeRequest`, `ProfileUpdateRequest`, `RegistrationRequest` |
| İstisna | `EmailAlreadyUsedException`, `InvalidCurrentPasswordException`, `PasswordMismatchException`, `SamePasswordException`, `SelfModificationException`, `UserNotFoundException` |
| Ayar | `SecurityConfig`, `PasswordConfig`, `LoginAttemptFilter`, `DataInitializer` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (14)

- [`AccountServiceTest.updateProfile_emailTaken_throws`](../../.github/prompts/AccountServiceTest/updateProfile_emailTaken_throws.prompt.md) · F-03 · Başka hesabın e-postasına geçilemez
- [`AccountServiceTest.changePassword_wrongCurrent_throws`](../../.github/prompts/AccountServiceTest/changePassword_wrongCurrent_throws.prompt.md) · F-04 · F-04: Mevcut şifre yanlışsa şifre değişmez
- [`AdminUserServiceTest.changeRole_otherUser_updatesRole`](../../.github/prompts/AdminUserServiceTest/changeRole_otherUser_updatesRole.prompt.md) · F-05 · Admin başka bir kullanıcının rolünü değiştirebilir
- [`AdminUserServiceTest.changeRole_self_throws`](../../.github/prompts/AdminUserServiceTest/changeRole_self_throws.prompt.md) · F-05 · Admin kendi rolünü değiştiremez
- [`AdminUserServiceTest.setLocked_otherUser_locksAccount`](../../.github/prompts/AdminUserServiceTest/setLocked_otherUser_locksAccount.prompt.md) · F-05 · Admin başka bir kullanıcıyı kilitleyebilir
- [`CustomUserDetailsServiceTest.loadUser_mapsRoleToAuthority`](../../.github/prompts/CustomUserDetailsServiceTest/loadUser_mapsRoleToAuthority.prompt.md) · G-02 · Kullanıcının rolü ROLE_ önekli yetkiye dönüşür
- [`CustomUserDetailsServiceTest.loadUser_lockedAccount_isLocked`](../../.github/prompts/CustomUserDetailsServiceTest/loadUser_lockedAccount_isLocked.prompt.md) · F-02 · Kilitli hesap kilitli olarak işaretlenir
- [`LoginAttemptsTest.fifthFailure_blocksEmail`](../../.github/prompts/LoginAttemptsTest/fifthFailure_blocksEmail.prompt.md) · G-06 · Beşinci hatalı denemeden sonra e-posta engellenir, büyük küçük harf ve boşluk fark etmez
- [`LoginAttemptsTest.block_endsAfterFifteenMinutes_andSuccessResets`](../../.github/prompts/LoginAttemptsTest/block_endsAfterFifteenMinutes_andSuccessResets.prompt.md) · G-06 · Engel 15 dakika sonra kalkar, başarılı giriş hatalı deneme sayısını sıfırlar
- [`UserServiceTest.register_validRequest_savesUser`](../../.github/prompts/UserServiceTest/register_validRequest_savesUser.prompt.md) · F-01, G-01 · Geçerli kayıt USER rolünde ve hash'lenmiş şifreyle kaydedilir
- [`UserServiceTest.register_normalizesEmail`](../../.github/prompts/UserServiceTest/register_normalizesEmail.prompt.md) · F-01 · E-posta boşluksuz ve küçük harfli kaydedilir
- [`UserServiceTest.register_duplicateEmail_throws`](../../.github/prompts/UserServiceTest/register_duplicateEmail_throws.prompt.md) · F-01 · Aynı e-postayla ikinci hesap açılamaz
- [`UserServiceTest.register_passwordMismatch_throws`](../../.github/prompts/UserServiceTest/register_passwordMismatch_throws.prompt.md) · F-01 · Şifre ve tekrarı eşleşmezse kayıt yapılmaz
- [`UserSessionsTest.end_expiresOnlyThatUsersSessions`](../../.github/prompts/UserSessionsTest/end_expiresOnlyThatUsersSessions.prompt.md) · G-07 · Yalnızca seçilen kullanıcının bütün açık oturumları sonlandırılır

**Entegrasyon** (12)

- [`AccountFlowIT.updateProfile_changesName`](../../.github/prompts/AccountFlowIT/updateProfile_changesName.prompt.md) · F-03 · F-03: Ad soyad güncellenir ve veritabanına yazılır
- [`AccountFlowIT.changePassword_success`](../../.github/prompts/AccountFlowIT/changePassword_success.prompt.md) · F-04 · F-04: Mevcut şifre doğruysa şifre değişir
- [`AdminUserManagementIT.admin_cannotLockSelf`](../../.github/prompts/AdminUserManagementIT/admin_cannotLockSelf.prompt.md) · F-05 · Admin kendi hesabını kilitleyemez
- [`AdminUserManagementIT.lockAndRoleChange_endActiveSessions`](../../.github/prompts/AdminUserManagementIT/lockAndRoleChange_endActiveSessions.prompt.md) · G-07 · Kilitlenen ve rolü değiştirilen kullanıcının açık oturumu hemen kapanır
- [`AuthFlowIT.register_success`](../../.github/prompts/AuthFlowIT/register_success.prompt.md) · F-01, G-01 · F-01: Başarılı kayıt sonrası login sayfasına yönlendirilir, şifre hash'li saklanır
- [`AuthFlowIT.login_lockedAccount`](../../.github/prompts/AuthFlowIT/login_lockedAccount.prompt.md) · F-02 · Kilitli hesap doğru şifreyle bile giriş yapamaz
- [`AuthFlowIT.fiveFailedLogins_blockTheEmail`](../../.github/prompts/AuthFlowIT/fiveFailedLogins_blockTheEmail.prompt.md) · G-06 · Aynı e-postayla 5 hatalı girişten sonra doğru şifre de 15 dakika kabul edilmez
- [`NavigationMenuIT.userMenu_showsLinksByRole`](../../.github/prompts/NavigationMenuIT/userMenu_showsLinksByRole.prompt.md) · — · Kullanıcı menüsündeki panel linkleri role göre değişir
- [`SecurityAccessIT.protectedPages_redirectAnonymousToLogin`](../../.github/prompts/SecurityAccessIT/protectedPages_redirectAnonymousToLogin.prompt.md) · G-02 · Giriş yapmayan kullanıcı login sayfasına yönlendirilir
- [`SecurityAccessIT.roleMatrix`](../../.github/prompts/SecurityAccessIT/roleMatrix.prompt.md) · G-02 · Rol bazlı yetki matrisi (src/test/resources/yetki-matrisi.csv)
- [`SecurityAccessIT.postWithoutCsrf_isForbidden`](../../.github/prompts/SecurityAccessIT/postWithoutCsrf_isForbidden.prompt.md) · G-03 · CSRF anahtarı olmadan gönderilen form 403 ile reddedilir, giriş yapmamış kişi de Türkçe 403 sayfasını görür, anahtarla gönderilen kabul edilir
- [`TicketFlowIT.organizer_cannotHoldSeats`](../../.github/prompts/TicketFlowIT/organizer_cannotHoldSeats.prompt.md) · F-11, G-02 · Organizatör bilet alamaz (403)

**Uçtan uca** (7)

- [`AccountJourneyE2E.customer_changesPassword_andLogsInWithNewOne`](../../.github/prompts/AccountJourneyE2E/customer_changesPassword_andLogsInWithNewOne.prompt.md) · F-04 · Müşteri Hesabım sayfasından şifresini değiştirir ve yeni şifresiyle giriş yapar
- [`AdminJourneyE2E.admin_opensPanelFromMenu`](../../.github/prompts/AdminJourneyE2E/admin_opensPanelFromMenu.prompt.md) · F-05 · Admin menüden admin paneline gider
- [`AdminJourneyE2E.admin_locksUser_thenUserCannotLogin`](../../.github/prompts/AdminJourneyE2E/admin_locksUser_thenUserCannotLogin.prompt.md) · F-05, F-02 · Admin bir kullanıcıyı kilitler, kilitli kullanıcı giriş yapamaz
- [`AuthJourneyE2E.register_thenLogin_showsNameInMenu`](../../.github/prompts/AuthJourneyE2E/register_thenLogin_showsNameInMenu.prompt.md) · F-01, F-02 · Kullanıcı kayıt olur, giriş yapar ve adı sağ üstteki menüde görünür
- [`AuthJourneyE2E.wrongPassword_showsError`](../../.github/prompts/AuthJourneyE2E/wrongPassword_showsError.prompt.md) · F-02 · Yanlış şifreyle giriş yapılamaz ve hata mesajı görünür
- [`AuthJourneyE2E.user_cannotOpenAdminPanel`](../../.github/prompts/AuthJourneyE2E/user_cannotOpenAdminPanel.prompt.md) · G-02 · Normal kullanıcı admin paneline girmeye çalışınca 403 sayfası açılır
- [`AuthJourneyE2E.protectedPage_returnsAfterLogin`](../../.github/prompts/AuthJourneyE2E/protectedPage_returnsAfterLogin.prompt.md) · G-02 · Korumalı sayfaya giden kullanıcı girişten sonra o sayfaya döner

## İlgili prompt

[prompts/04-user-management.md](../prompts/04-user-management.md)
