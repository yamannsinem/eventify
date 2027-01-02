# Modül · Kullanıcı ve roller

## Amaç

Ziyaretçinin hesap açması, giriş ve çıkış yapması, giriş yapmış her kullanıcının profilini ve şifresini yönetmesi; profil fotoğrafı ve telefonunu eklemesi; müşterinin organizatör olmak için başvurması ve adminin başvuruyu onaylaması ya da reddetmesi; üç rolün (müşteri, organizatör, admin) adres düzeyindeki yetkileri, rol panelleri ve adminin kullanıcıların rolünü değiştirip hesaplarını kilitlemesi. Kimlik doğrulamanın ayrıntıları [06-authentication-authorization.md](../06-authentication-authorization.md) belgesindedir.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-01 | Kayıt olma | Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. KVKK aydınlatma metninin okunduğu onaylanmadan kayıt yapılmaz. Yeni hesap müşteri rolüyle açılır. |
| F-02 | Giriş ve çıkış | E-posta ve şifreyle giriş yapılır. Yanlış şifrede hata gösterilir. Kilitli hesap giriş yapamaz. |
| F-03 | Profil güncelleme | Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir. |
| F-04 | Şifre değiştirme | Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli. |
| F-05 | Kullanıcı yönetimi | Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez. |
| F-21 | Organizatör başvurusu | Müşteri Hesabım sayfasından organizasyon adı, telefon (05xx xxx xx xx), 81 il listesinden il, isteğe bağlı web adresi ve 30-1000 karakterlik açıklamayla organizatör olmak için başvurur. Aynı anda tek bekleyen başvurusu olabilir; organizatör ve admin başvuramaz. Admin onaylarsa kullanıcı organizatör olur ve açık oturumu kapanır. Admin reddederse en az 10 karakterlik gerekçe yazar, müşteri gerekçeyi görür ve yeniden başvurabilir. Sonuçlanmış başvuru yeniden karara bağlanamaz. |
| F-22 | Profil fotoğrafı ve telefon | Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür. |
| G-01 | Güvenlik | Şifreler BCrypt ile saklanır. |
| G-02 | Güvenlik | Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir. |
| G-03 | Güvenlik | Bütün POST formları CSRF anahtarı ister, anahtarsız istek 403 döner ve giriş yapmamış kişiye de Türkçe "Erişim engellendi" sayfası gösterilir. |
| G-06 | Güvenlik | Aynı e-postayla üst üste 5 hatalı giriş yapılırsa o e-postayla 15 dakika giriş yapılamaz (`302 /login?blocked`), doğru şifre de kabul edilmez. Başarılı giriş hatalı deneme sayısını sıfırlar. |
| G-07 | Güvenlik | Admin bir kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde o kullanıcının açık oturumları hemen kapanır; kullanıcı bir sonraki istekte `302 /login?expired` alır. |
| G-08 | Güvenlik | Her cevap içerik güvenlik politikası (CSP) başlığı taşır: betik yalnızca sitenin kendi dosyalarından yüklenir, satır içi betik yoktur, formlar yalnızca siteye gönderilir, site başka bir sitede çerçeve içinde açılamaz. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Kayıt formunda ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir; şifreler eşleşmezse kayıt yapılmaz.
- E-posta boşlukları silinip küçük harfe çevrilerek saklanır; aynı e-postayla ikinci hesap açılamaz (büyük küçük harf fark etmez).
- KVKK aydınlatma metninin okunduğu onaylanmadan kayıt yapılmaz.
- Yeni hesap her zaman `USER` rolüyle açılır, şifre BCrypt özetiyle saklanır.
- Organizatör olmak isteyen müşteri Hesabım sayfasından başvurur: organizasyon adı, 05xx biçiminde telefon, 81 il listesinden il, isteğe bağlı http(s) web adresi ve 30-1000 karakter açıklama istenir. Aynı anda tek bekleyen başvuru olabilir, organizatör ve admin başvuramaz.
- Admin `/admin/applications` sayfasında başvuruyu onaylarsa kullanıcının rolü `ORGANIZER` olur ve açık oturumu kapanır. Reddederse en az 10 karakterlik gerekçe yazar; müşteri gerekçeyi görür ve yeniden başvurabilir. Sonuçlanmış başvuru değiştirilemez. Admin rolü başvuruyla alınamaz.
- Kilitli hesap doğru şifreyle de giriş yapamaz.
- Profilde başka bir hesabın e-postasına geçilemez; e-posta değişirse kullanıcı yeniden giriş yapar.
- Profil fotoğrafı JPG, PNG ya da WebP olur ve en fazla 2 MB'tır; tür dosya adından değil ilk baytlardan anlaşılır (`AvatarService.detectType`), SVG ve diğer dosyalar reddedilir. Fotoğraf `user_avatars` tablosunda tek kayıttır, yenisi eskisinin yerine yazılır. 5 MB'ı aşan istek `UploadLimitAdvice` ile profil sayfasına hata mesajıyla döner.
- Fotoğraf üst menüde adın yanında, yoksa adın baş harfi görünür; `GET /me/avatar` yalnızca giriş yapmış kullanıcının kendi fotoğrafını döner, fotoğraf yoksa `404`.
- Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde yazılır (başında +90 ya da 0 olabilir); boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir.
- Şifre değiştirmek için mevcut şifre doğru girilmeli, yeni şifre eskisinden farklı olmalı ve tekrarıyla eşleşmelidir.
- Roller `USER`, `ORGANIZER`, `ADMIN` değerleridir; Spring Security yetkisi `ROLE_` önekiyle oluşur.
- Admin başka bir kullanıcının rolünü değiştirir, hesabını kilitler ve kilidini açar; kendi rolünü değiştiremez ve kendini kilitleyemez. Tanımsız rol değeri `400` döner.
- Rolü yetmeyen kullanıcı `403`, giriş yapmamış kişi `302 /login` alır. Tam matris `src/test/resources/yetki-matrisi.csv` dosyasındadır.
- Her cevap `Content-Security-Policy` başlığı taşır: betik yalnızca sitenin kendi dosyalarından yüklenir, satır içi betik yok, form yalnızca siteye gider, çerçeveleme yasak (`SecurityConfig`).
- Bütün POST formları CSRF anahtarı taşır; anahtarsız istek `403` döner, giriş yapmamış kişi de Türkçe 403 sayfasını görür.
- Aynı e-postayla üst üste 5 hatalı girişten sonra o e-posta 15 dakika giriş yapamaz (`/login?blocked`); başarılı giriş sayacı sıfırlar.
- Admin kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde kullanıcının açık oturumları kapanır, sonraki istekte `/login?expired` adresine yönlenir.
- `/me` giriş yapmış herkese, `/organizer` yalnızca organizatöre, `/admin` yalnızca admine açılır. Kullanıcı menüsündeki linkler role göre değişir; zil ve okunmamış bildirim sayısı `NavigationAdvice` ile her sayfaya eklenir.
- İlk admin ve demo hesaplar `DataInitializer` ile `.env` dosyasındaki şifrelerle oluşturulur.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `POST /login` (`email`, `password`) | Ziyaretçi | Başarılı: `302` önce gidilmek istenen sayfaya ya da `/`. Hatalı şifre veya kilitli hesap: `302 /login?error`. 5 hatalı denemeden sonra: `302 /login?blocked` |
| `POST /register` (`fullName`, `email`, `password`, `confirmPassword`, `kvkkAccepted=true`) | Ziyaretçi | Başarılı: `302 /login?registered`. Hatalı, kullanılan e-posta veya KVKK onayı yok: `200` |
| `GET /me`, `/me/profile`, `/me/password` | Giriş yapmış herkes | `200` |
| `POST /me/profile` (`fullName`, `email`, isteğe bağlı `phone`) | Giriş yapmış herkes | Başarılı: `302 /me/profile`. E-posta değişirse oturum kapanır: `302 /login?emailChanged`. Hatalı alan: `200` |
| `POST /me/password` (`currentPassword`, `newPassword`, `confirmNewPassword`) | Giriş yapmış herkes | Başarılı: `302 /me/password`. Yanlış mevcut şifre: `200` |
| `GET /me/avatar` | Giriş yapmış herkes | Fotoğraf varsa `200` ve görsel, yoksa `404` |
| `POST /me/avatar` (`photo`, çok parçalı form) | Giriş yapmış herkes | `302 /me/profile`. Görsel olmayan ya da 2 MB'tan büyük dosyada aynı adrese hata mesajıyla döner |
| `POST /me/avatar/remove` | Giriş yapmış herkes | `302 /me/profile` |
| `GET /me/organizer-application` | Müşteri | `200`. Organizatör ve admin: `403` |
| `POST /me/organizer-application` (`organizationName`, `phone`, `city`, `website`, `description`) | Müşteri | Başarılı: `302 /me/organizer-application`. Hatalı alan veya bekleyen başvuru varken: `200` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/applications` | Admin | `200`. Diğer roller: `403` |
| `POST /admin/applications/{id}/approve` | Admin | `302 /admin/applications`; başvuran organizatör olur. Sonuçlanmış başvuruda hata mesajı |
| `POST /admin/applications/{id}/reject` (`note`, en az 10 karakter) | Admin | `302 /admin/applications`; gerekçe kısaysa başvuru bekler ve hata mesajı gösterilir |
| `POST /admin/users/{id}/role` (`role`: `ADMIN`, `ORGANIZER`, `USER`) | Admin | `302 /admin/users` |
| `POST /admin/users/{id}/lock`, `/admin/users/{id}/unlock` | Admin | `302 /admin/users` |

## Sayfalar

`templates/auth/login.html`, `templates/auth/register.html`, `templates/user/dashboard.html`, `templates/user/profile.html`, `templates/user/password.html`, `templates/user/organizer-application.html`, `templates/organizer/dashboard.html`, `templates/admin/dashboard.html`, `templates/admin/users.html`, `templates/admin/applications.html`, `templates/fragments/layout.html`, `templates/error/403.html`

## Sınıflar

Paket: `com.eventify.common.web`, `com.eventify.config`, `com.eventify.user`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `ApplicationStatus`, `OrganizerApplication`, `Role`, `User`, `UserAvatar` |
| Repository | `OrganizerApplicationRepository`, `UserAvatarRepository`, `UserRepository` |
| Servis | `AccountService`, `AdminUserService`, `AvatarService`, `CustomUserDetailsService`, `LoginAttempts`, `OrganizerApplicationService`, `UserService`, `UserSessions` |
| Controller | `AccountController`, `AdminApplicationController`, `AdminUserController`, `AuthController`, `OrganizerApplicationController`, `PageController`, `NavigationAdvice`, `UploadLimitAdvice` |
| Form ve veri nesnesi | `OrganizerApplicationForm`, `PasswordChangeRequest`, `ProfileUpdateRequest`, `RegistrationRequest` |
| İstisna | `ApplicationException`, `AvatarException`, `EmailAlreadyUsedException`, `InvalidCurrentPasswordException`, `PasswordMismatchException`, `SamePasswordException`, `SelfModificationException`, `UserNotFoundException` |
| Ayar | `SecurityConfig`, `PasswordConfig`, `LoginAttemptFilter`, `DataInitializer` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (28)

- [`AccountServiceTest.updateProfile_emailTaken_throws`](../../.github/prompts/AccountServiceTest/updateProfile_emailTaken_throws.prompt.md) · F-03 · Başka hesabın e-postasına geçilemez
- [`AccountServiceTest.changePassword_wrongCurrent_throws`](../../.github/prompts/AccountServiceTest/changePassword_wrongCurrent_throws.prompt.md) · F-04 · F-04: Mevcut şifre yanlışsa şifre değişmez
- [`AccountServiceTest.updateProfile_savesPhone_andBlankPhoneClearsIt`](../../.github/prompts/AccountServiceTest/updateProfile_savesPhone_andBlankPhoneClearsIt.prompt.md) · F-22, F-03 · Telefon boşlukları silinerek kaydedilir, boş bırakılırsa silinir; e-posta değişmezse oturum kapanmaz
- [`AccountServiceTest.changePassword_mismatchOrSamePassword_isRejected`](../../.github/prompts/AccountServiceTest/changePassword_mismatchOrSamePassword_isRejected.prompt.md) · F-04 · F-04: Yeni şifre tekrarıyla eşleşmezse ya da eskisiyle aynıysa şifre değişmez
- [`AdminUserServiceTest.changeRole_otherUser_updatesRole`](../../.github/prompts/AdminUserServiceTest/changeRole_otherUser_updatesRole.prompt.md) · F-05 · Admin başka bir kullanıcının rolünü değiştirebilir
- [`AdminUserServiceTest.changeRole_self_throws`](../../.github/prompts/AdminUserServiceTest/changeRole_self_throws.prompt.md) · F-05 · Admin kendi rolünü değiştiremez
- [`AdminUserServiceTest.setLocked_otherUser_locksAccount`](../../.github/prompts/AdminUserServiceTest/setLocked_otherUser_locksAccount.prompt.md) · F-05 · Admin başka bir kullanıcıyı kilitleyebilir
- [`AvatarServiceTest.upload_detectsTypeFromContent`](../../.github/prompts/AvatarServiceTest/upload_detectsTypeFromContent.prompt.md) · F-22 · Fotoğrafın türü uzantıdan değil dosyanın ilk baytlarından anlaşılır
- [`AvatarServiceTest.upload_rejectsEmptyTooLargeOrNonImage`](../../.github/prompts/AvatarServiceTest/upload_rejectsEmptyTooLargeOrNonImage.prompt.md) · F-22 · Boş, 2 MB'tan büyük ya da resim olmayan dosya (SVG dahil) kaydedilmez
- [`AvatarServiceTest.upload_replacesExistingPhoto`](../../.github/prompts/AvatarServiceTest/upload_replacesExistingPhoto.prompt.md) · F-22 · Yeni fotoğraf eskisinin yerine yazılır, ikinci kayıt açılmaz
- [`CustomUserDetailsServiceTest.loadUser_mapsRoleToAuthority`](../../.github/prompts/CustomUserDetailsServiceTest/loadUser_mapsRoleToAuthority.prompt.md) · G-02 · Kullanıcının rolü ROLE_ önekli yetkiye dönüşür
- [`CustomUserDetailsServiceTest.loadUser_lockedAccount_isLocked`](../../.github/prompts/CustomUserDetailsServiceTest/loadUser_lockedAccount_isLocked.prompt.md) · F-02 · Kilitli hesap kilitli olarak işaretlenir
- [`FormValidationTest.registration_lengthBoundaries`](../../.github/prompts/FormValidationTest/registration_lengthBoundaries.prompt.md) · F-01 · Kayıt formu: şifre 8-64 karakter, ad soyad boş olamaz ve en fazla 100 karakter
- [`FormValidationTest.registration_emailFormat`](../../.github/prompts/FormValidationTest/registration_emailFormat.prompt.md) · F-01 · Kayıt formu: e-posta boş olamaz ve geçerli biçimde olmalı
- [`FormValidationTest.phoneFormats_forApplicationAndProfile`](../../.github/prompts/FormValidationTest/phoneFormats_forApplicationAndProfile.prompt.md) · F-21, F-22 · Telefon 05xx xxx xx xx biçiminde olmalı; başvuruda zorunlu, profilde boş bırakılabilir
- [`FormValidationTest.application_descriptionAndWebsite`](../../.github/prompts/FormValidationTest/application_descriptionAndWebsite.prompt.md) · F-21 · Organizatör başvurusu: açıklama 30-1000 karakter, web adresi boş ya da http(s):// ile başlar
- [`LoginAttemptsTest.fifthFailure_blocksEmail`](../../.github/prompts/LoginAttemptsTest/fifthFailure_blocksEmail.prompt.md) · G-06 · Beşinci hatalı denemeden sonra e-posta engellenir, büyük küçük harf ve boşluk fark etmez
- [`LoginAttemptsTest.block_endsAfterFifteenMinutes_andSuccessResets`](../../.github/prompts/LoginAttemptsTest/block_endsAfterFifteenMinutes_andSuccessResets.prompt.md) · G-06 · Engel 15 dakika sonra kalkar, başarılı giriş hatalı deneme sayısını sıfırlar
- [`OrganizerApplicationServiceTest.apply_savesPendingApplication`](../../.github/prompts/OrganizerApplicationServiceTest/apply_savesPendingApplication.prompt.md) · F-21 · Müşterinin başvurusu değerlendirilmek üzere bekleyen başvuru olarak kaydedilir
- [`OrganizerApplicationServiceTest.apply_withPendingApplicationOrUnknownCity_isRejected`](../../.github/prompts/OrganizerApplicationServiceTest/apply_withPendingApplicationOrUnknownCity_isRejected.prompt.md) · F-21 · Bekleyen başvurusu olan müşteri ikinci kez başvuramaz, listede olmayan il kabul edilmez
- [`OrganizerApplicationServiceTest.apply_byNonCustomer_isRejected`](../../.github/prompts/OrganizerApplicationServiceTest/apply_byNonCustomer_isRejected.prompt.md) · F-21 · Organizatör ve admin hesapları organizatör başvurusu yapamaz
- [`OrganizerApplicationServiceTest.approve_makesUserOrganizer_andEndsSessions`](../../.github/prompts/OrganizerApplicationServiceTest/approve_makesUserOrganizer_andEndsSessions.prompt.md) · F-21, G-07 · Onaylanan başvuruda kullanıcı organizatör olur ve açık oturumu kapatılır
- [`OrganizerApplicationServiceTest.reject_requiresReason_andDecidedApplicationCannotChange`](../../.github/prompts/OrganizerApplicationServiceTest/reject_requiresReason_andDecidedApplicationCannotChange.prompt.md) · F-21 · Ret için en az 10 karakterlik gerekçe gerekir, sonuçlanmış başvuru yeniden karara bağlanamaz
- [`UserServiceTest.register_validRequest_savesUser`](../../.github/prompts/UserServiceTest/register_validRequest_savesUser.prompt.md) · F-01, G-01 · Geçerli kayıt USER rolünde ve hash'lenmiş şifreyle kaydedilir
- [`UserServiceTest.register_normalizesEmail`](../../.github/prompts/UserServiceTest/register_normalizesEmail.prompt.md) · F-01 · E-posta boşluksuz ve küçük harfli kaydedilir
- [`UserServiceTest.register_duplicateEmail_throws`](../../.github/prompts/UserServiceTest/register_duplicateEmail_throws.prompt.md) · F-01 · Aynı e-postayla ikinci hesap açılamaz
- [`UserServiceTest.register_passwordMismatch_throws`](../../.github/prompts/UserServiceTest/register_passwordMismatch_throws.prompt.md) · F-01 · Şifre ve tekrarı eşleşmezse kayıt yapılmaz
- [`UserSessionsTest.end_expiresOnlyThatUsersSessions`](../../.github/prompts/UserSessionsTest/end_expiresOnlyThatUsersSessions.prompt.md) · G-07 · Yalnızca seçilen kullanıcının bütün açık oturumları sonlandırılır

**Entegrasyon** (23)

- [`AccountFlowIT.updateProfile_changesName`](../../.github/prompts/AccountFlowIT/updateProfile_changesName.prompt.md) · F-03 · F-03: Ad soyad güncellenir ve veritabanına yazılır
- [`AccountFlowIT.changePassword_success`](../../.github/prompts/AccountFlowIT/changePassword_success.prompt.md) · F-04 · F-04: Mevcut şifre doğruysa şifre değişir
- [`AccountFlowIT.avatar_uploadShowRemove`](../../.github/prompts/AccountFlowIT/avatar_uploadShowRemove.prompt.md) · F-22 · Profil fotoğrafı yüklenir, menüde görünür, sahibine resim olarak döner ve kaldırılır
- [`AccountFlowIT.avatarRejectsNonImage_andPhoneIsValidated`](../../.github/prompts/AccountFlowIT/avatarRejectsNonImage_andPhoneIsValidated.prompt.md) · F-22 · Resim olmayan dosya reddedilir; telefon biçimi doğrulanır, kaydedilir ve organizatör başvurusunda hazır gelir
- [`AccountFlowIT.updateProfile_errors_andEmailChangeLogsOut`](../../.github/prompts/AccountFlowIT/updateProfile_errors_andEmailChangeLogsOut.prompt.md) · F-03 · F-03: Hatalı profil formu sayfada kalır, başka hesabın e-postası reddedilir, e-posta değişince yeniden giriş istenir
- [`AccountFlowIT.changePassword_errorsShownOnForm`](../../.github/prompts/AccountFlowIT/changePassword_errorsShownOnForm.prompt.md) · F-04 · F-04: Yanlış mevcut şifre, eşleşmeyen tekrar, aynı şifre ve kısa şifre formda hata olarak gösterilir
- [`AdminUserManagementIT.admin_cannotLockSelf`](../../.github/prompts/AdminUserManagementIT/admin_cannotLockSelf.prompt.md) · F-05 · Admin kendi hesabını kilitleyemez
- [`AdminUserManagementIT.lockAndRoleChange_endActiveSessions`](../../.github/prompts/AdminUserManagementIT/lockAndRoleChange_endActiveSessions.prompt.md) · G-07 · Kilitlenen ve rolü değiştirilen kullanıcının açık oturumu hemen kapanır
- [`AdminUserManagementIT.roleChangeErrors_andUnlock`](../../.github/prompts/AdminUserManagementIT/roleChangeErrors_andUnlock.prompt.md) · F-05 · Admin kendi rolünü ve olmayan kullanıcıyı değiştiremez, kilitli hesabın kilidini açabilir
- [`AuthFlowIT.register_success`](../../.github/prompts/AuthFlowIT/register_success.prompt.md) · F-01, G-01 · F-01: KVKK onayı olmadan kayıt yapılmaz ve şifre uyuşmazlığı da aynı anda gösterilir, onaylı kayıt login sayfasına yönlendirir, şifre hash'li saklanır
- [`AuthFlowIT.login_lockedAccount`](../../.github/prompts/AuthFlowIT/login_lockedAccount.prompt.md) · F-02 · Kilitli hesap doğru şifreyle bile giriş yapamaz
- [`AuthFlowIT.fiveFailedLogins_blockTheEmail`](../../.github/prompts/AuthFlowIT/fiveFailedLogins_blockTheEmail.prompt.md) · G-06 · Aynı e-postayla 5 hatalı girişten sonra doğru şifre de 15 dakika kabul edilmez
- [`AuthFlowIT.register_duplicateEmailOrMismatch_isRejected`](../../.github/prompts/AuthFlowIT/register_duplicateEmailOrMismatch_isRejected.prompt.md) · F-01 · Kayıtlı e-postayla ya da eşleşmeyen şifre tekrarıyla kayıt yapılmaz, hata formda gösterilir
- [`FollowFlowIT.waitlist_onlyForCustomers_andOnlyWhenSoldOut`](../../.github/prompts/FollowFlowIT/waitlist_onlyForCustomers_andOnlyWhenSoldOut.prompt.md) · F-23, G-02 · Bekleme listesi yalnızca müşteriye ve yalnızca tükenen etkinlikte açıktır, listeden çıkış site içine döner
- [`NavigationMenuIT.userMenu_showsLinksByRole`](../../.github/prompts/NavigationMenuIT/userMenu_showsLinksByRole.prompt.md) · — · Kullanıcı menüsündeki panel linkleri role göre değişir
- [`OrganizerApplicationIT.customer_applies_adminApproves_customerBecomesOrganizer`](../../.github/prompts/OrganizerApplicationIT/customer_applies_adminApproves_customerBecomesOrganizer.prompt.md) · F-21 · Müşteri başvurur, ikinci başvurusu engellenir, admin onaylayınca organizatör olur
- [`OrganizerApplicationIT.onlyCustomersApply_onlyAdminsDecide_rejectNeedsReason`](../../.github/prompts/OrganizerApplicationIT/onlyCustomersApply_onlyAdminsDecide_rejectNeedsReason.prompt.md) · F-21, G-02 · Başvuru sayfası yalnızca müşteriye, karar yalnızca admine açıktır, gerekçesiz ret yapılmaz
- [`OrganizerApplicationIT.invalidForm_andDecidedApplicationCannotBeApprovedAgain`](../../.github/prompts/OrganizerApplicationIT/invalidForm_andDecidedApplicationCannotBeApprovedAgain.prompt.md) · F-21 · Eksik başvuru formu hatalarıyla geri döner, sonuçlanmış başvuru ikinci kez onaylanamaz
- [`SecurityAccessIT.protectedPages_redirectAnonymousToLogin`](../../.github/prompts/SecurityAccessIT/protectedPages_redirectAnonymousToLogin.prompt.md) · G-02 · Giriş yapmayan kullanıcı login sayfasına yönlendirilir
- [`SecurityAccessIT.roleMatrix`](../../.github/prompts/SecurityAccessIT/roleMatrix.prompt.md) · G-02 · Rol bazlı yetki matrisi: her sayfa giriş yapmamış kişi, müşteri, organizatör ve admin için (src/test/resources/yetki-matrisi.csv)
- [`SecurityAccessIT.postWithoutCsrf_isForbidden`](../../.github/prompts/SecurityAccessIT/postWithoutCsrf_isForbidden.prompt.md) · G-03 · CSRF anahtarı olmadan gönderilen form 403 ile reddedilir, giriş yapmamış kişi de Türkçe 403 sayfasını görür, anahtarla gönderilen kabul edilir
- [`SecurityAccessIT.pages_carryContentSecurityPolicy`](../../.github/prompts/SecurityAccessIT/pages_carryContentSecurityPolicy.prompt.md) · G-08 · Her sayfa içerik güvenlik politikası (CSP) ile gelir: yalnızca kendi sitesinden betik, dış siteye form ve çerçeveleme yok
- [`TicketFlowIT.organizer_cannotHoldSeats`](../../.github/prompts/TicketFlowIT/organizer_cannotHoldSeats.prompt.md) · F-11, G-02 · Organizatör bilet alamaz (403)

**Uçtan uca** (9)

- [`AccountJourneyE2E.customer_changesPassword_andLogsInWithNewOne`](../../.github/prompts/AccountJourneyE2E/customer_changesPassword_andLogsInWithNewOne.prompt.md) · F-04 · Müşteri Hesabım sayfasından şifresini değiştirir ve yeni şifresiyle giriş yapar
- [`AccountJourneyE2E.customer_uploadsPhoto_andAddsPhone`](../../.github/prompts/AccountJourneyE2E/customer_uploadsPhoto_andAddsPhone.prompt.md) · F-22 · Müşteri Profilim sayfasından fotoğraf yükler ve telefonunu ekler, fotoğraf menüde görünür
- [`AdminJourneyE2E.admin_opensPanelFromMenu`](../../.github/prompts/AdminJourneyE2E/admin_opensPanelFromMenu.prompt.md) · F-05 · Admin menüden admin paneline gider
- [`AdminJourneyE2E.admin_locksUser_thenUserCannotLogin`](../../.github/prompts/AdminJourneyE2E/admin_locksUser_thenUserCannotLogin.prompt.md) · F-05, F-02 · Admin bir kullanıcıyı kilitler, kilitli kullanıcı giriş yapamaz
- [`AuthJourneyE2E.register_thenLogin_showsNameInMenu`](../../.github/prompts/AuthJourneyE2E/register_thenLogin_showsNameInMenu.prompt.md) · F-01, F-02 · Kullanıcı kayıt olur, giriş yapar ve adı sağ üstteki menüde görünür
- [`AuthJourneyE2E.wrongPassword_showsError`](../../.github/prompts/AuthJourneyE2E/wrongPassword_showsError.prompt.md) · F-02 · Yanlış şifreyle giriş yapılamaz ve hata mesajı görünür
- [`AuthJourneyE2E.user_cannotOpenAdminPanel`](../../.github/prompts/AuthJourneyE2E/user_cannotOpenAdminPanel.prompt.md) · G-02 · Normal kullanıcı admin paneline girmeye çalışınca 403 sayfası açılır
- [`AuthJourneyE2E.protectedPage_returnsAfterLogin`](../../.github/prompts/AuthJourneyE2E/protectedPage_returnsAfterLogin.prompt.md) · G-02 · Korumalı sayfaya giden kullanıcı girişten sonra o sayfaya döner
- [`OrganizerApplicationJourneyE2E.customerApplies_adminApproves_customerOpensOrganizerPanel`](../../.github/prompts/OrganizerApplicationJourneyE2E/customerApplies_adminApproves_customerOpensOrganizerPanel.prompt.md) · F-21 · Müşteri Hesabım'dan başvurur, admin onaylar, müşteri yeniden girince organizatör panelini açar

## İlgili prompt

[prompts/04-user-management.md](../prompts/04-user-management.md)
