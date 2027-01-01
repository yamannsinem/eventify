# Modül · Rol yönetimi

## Amaç

Üç rolün (müşteri, organizatör, admin) tanımı, adres düzeyindeki rol yetkileri ve adminin kullanıcıların rolünü değiştirip hesaplarını kilitlemesi.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-05 | Kullanıcı yönetimi | Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez. |
| G-02 | Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir. | Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Roller `USER`, `ORGANIZER`, `ADMIN` değerleridir; Spring Security yetkisi `ROLE_` önekiyle oluşur.
- Admin başka bir kullanıcının rolünü değiştirir, hesabını kilitler ve kilidini açar; her işlem işlem kaydına yazılır.
- Admin kendi rolünü değiştiremez ve kendini kilitleyemez.
- Tanımsız bir rol değeri gönderilirse `400` döner.
- Rolü yetmeyen kullanıcı `403`, giriş yapmamış kişi `302 /login` alır. Tam matris `src/test/resources/yetki-matrisi.csv` dosyasındadır.
- İlk admin ve demo hesaplar `DataInitializer` ile `.env` dosyasındaki şifrelerle oluşturulur.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/coupons`, `/admin/logs` | Admin | `200`. Diğer roller: `403` |
| `POST /admin/users/{id}/role` (`role`: `ADMIN`, `ORGANIZER`, `USER`) | Admin | `302 /admin/users` |
| `POST /admin/users/{id}/lock`, `/admin/users/{id}/unlock` | Admin | `302 /admin/users` |

## Sayfalar

`templates/admin/users.html`, `templates/error/403.html`

## Sınıflar

Paket: `com.eventify.config`, `com.eventify.user`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `Role`, `SecurityConfig`, `DataInitializer` |
| Servis | `AdminUserService` |
| Controller | `AdminUserController` |
| İstisna | `SelfModificationException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (4)

- [`AdminUserServiceTest.changeRole_otherUser_updatesRole`](../../.github/prompts/AdminUserServiceTest/changeRole_otherUser_updatesRole.prompt.md) · F-05, F-25 · Admin başka bir kullanıcının rolünü değiştirebilir ve işlem kayda geçer
- [`AdminUserServiceTest.setLocked_otherUser_locksAccount`](../../.github/prompts/AdminUserServiceTest/setLocked_otherUser_locksAccount.prompt.md) · F-05 · Admin başka bir kullanıcıyı kilitleyebilir
- [`AdminUserServiceTest.changeRole_self_throws`](../../.github/prompts/AdminUserServiceTest/changeRole_self_throws.prompt.md) · F-05 · BR-11: Admin kendi rolünü değiştiremez
- [`CustomUserDetailsServiceTest.loadUser_mapsRoleToAuthority`](../../.github/prompts/CustomUserDetailsServiceTest/loadUser_mapsRoleToAuthority.prompt.md) · G-02 · Kullanıcının rolü ROLE_ önekli yetkiye dönüşür

**Entegrasyon** (11)

- [`AdminCouponAuditIT.nonAdmins_areForbidden`](../../.github/prompts/AdminCouponAuditIT/nonAdmins_areForbidden.prompt.md) · F-21, F-25, G-02 · Kupon ve işlem kaydı sayfalarını admin dışındaki roller açamaz
- [`AdminUserManagementIT.admin_changesRole`](../../.github/prompts/AdminUserManagementIT/admin_changesRole.prompt.md) · F-05 · Admin bir kullanıcının rolünü değiştirir
- [`AdminUserManagementIT.admin_locksUser`](../../.github/prompts/AdminUserManagementIT/admin_locksUser.prompt.md) · F-05 · Admin bir kullanıcıyı kilitler
- [`AdminUserManagementIT.admin_cannotLockSelf`](../../.github/prompts/AdminUserManagementIT/admin_cannotLockSelf.prompt.md) · F-05 · BR-11: Admin kendi hesabını kilitleyemez
- [`FollowFlowIT.organizerAndAdmin_cannotFollow`](../../.github/prompts/FollowFlowIT/organizerAndAdmin_cannotFollow.prompt.md) · F-16, G-02 · Organizatör ve admin takip edemez, favori ekleyemez
- [`FollowFlowIT.anonymous_isSentToLogin`](../../.github/prompts/FollowFlowIT/anonymous_isSentToLogin.prompt.md) · G-02 · Giriş yapmamış kullanıcı takip etmek isterse giriş sayfasına yönlenir
- [`ReviewFlowIT.organizer_cannotPostReview`](../../.github/prompts/ReviewFlowIT/organizer_cannotPostReview.prompt.md) · F-24, G-02 · Organizatör değerlendirme gönderemez
- [`SecurityAccessIT.publicPages_areOpen`](../../.github/prompts/SecurityAccessIT/publicPages_areOpen.prompt.md) · G-02 · Herkese açık sayfalar giriş yapmadan açılır
- [`SecurityAccessIT.protectedPages_redirectAnonymousToLogin`](../../.github/prompts/SecurityAccessIT/protectedPages_redirectAnonymousToLogin.prompt.md) · G-02 · Giriş yapmayan kullanıcı login sayfasına yönlendirilir
- [`SecurityAccessIT.roleMatrix`](../../.github/prompts/SecurityAccessIT/roleMatrix.prompt.md) · G-02 · Rol bazlı yetki matrisi (src/test/resources/yetki-matrisi.csv)
- [`TicketFlowIT.organizer_cannotHoldSeats`](../../.github/prompts/TicketFlowIT/organizer_cannotHoldSeats.prompt.md) · F-11, G-02 · Organizatör bilet alamaz (403)

**Uçtan uca** (4)

- [`AdminJourneyE2E.admin_opensPanelFromMenu`](../../.github/prompts/AdminJourneyE2E/admin_opensPanelFromMenu.prompt.md) · F-05 · Admin menüden admin paneline gider
- [`AdminJourneyE2E.admin_locksUser_thenUserCannotLogin`](../../.github/prompts/AdminJourneyE2E/admin_locksUser_thenUserCannotLogin.prompt.md) · F-05, F-02 · Admin bir kullanıcıyı kilitler, kilitli kullanıcı giriş yapamaz
- [`AuthJourneyE2E.user_cannotOpenAdminPanel`](../../.github/prompts/AuthJourneyE2E/user_cannotOpenAdminPanel.prompt.md) · G-02 · Normal kullanıcı admin paneline girmeye çalışınca 403 sayfası açılır
- [`AuthJourneyE2E.protectedPage_returnsAfterLogin`](../../.github/prompts/AuthJourneyE2E/protectedPage_returnsAfterLogin.prompt.md) · G-02 · Korumalı sayfaya giden kullanıcı girişten sonra o sayfaya döner

## İlgili prompt

[prompts/05-role-management.md](../prompts/05-role-management.md)
