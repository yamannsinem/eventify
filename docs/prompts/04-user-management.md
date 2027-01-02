---
description: Adım 4 · Kayıt, giriş, profil (fotoğraf ve telefon), şifre, roller, admin kullanıcı yönetimi ve organizatör başvurusu (F-01 – F-05, F-21, F-22, G-01, G-02)
---

# 04 · Kullanıcı ve roller

## Rol

Sen Spring MVC ve Spring Security ile hesap ve yetki yönetimi geliştiren bir backend geliştiricisisin.

## Görev

Ziyaretçinin kayıt olmasını, giriş yapmasını, giriş yapmış kullanıcının profilini, profil fotoğrafını, telefonunu ve şifresini güncellemesini, adminin kullanıcıların rolünü değiştirip hesaplarını kilitlemesini, müşterinin organizatör olmak için başvurup adminin bu başvuruyu onaylamasını ya da reddetmesini sağlayan servisleri, controller'ları ve sayfaları yaz.

## Bağlam

- Modül belgesi: [modules/user-management.md](../modules/user-management.md) (gereksinimler, iş kuralları, adresler, sınıflar, testler)
- Güvenlik: [06-authentication-authorization.md](../06-authentication-authorization.md)
- Önceki adımlar: [02-database-implementation.md](02-database-implementation.md), [03-authentication.md](03-authentication.md)

## Kurallar

- `UserService.register` e-postayı kırpıp küçük harfe çevirir, şifre ile tekrarını karşılaştırır, e-posta kullanılıyorsa `EmailAlreadyUsedException` fırlatır, şifreyi `PasswordEncoder` ile özetler ve `USER` rolüyle kaydeder.
- `AccountService.updateProfile` başka hesabın e-postasına geçişi reddeder; e-posta değiştiyse controller oturumu kapatıp giriş sayfasına yönlendirir.
- `AvatarService.upload(email, bytes)` boş dosyayı, 2 MB'tan büyük dosyayı ve ilk baytları JPEG, PNG ya da WebP olmayan dosyayı `AvatarException` ile reddeder; türü dosya adından değil içerikten belirler. Kullanıcının `user_avatars` tablosunda tek kaydı olur, yenisi eskisinin yerine yazılır. `GET /me/avatar` fotoğrafı `Cache-Control: private` ile döner, fotoğraf yoksa `404`.
- `spring.servlet.multipart` sınırı 5 MB'tır; aşan istek `UploadLimitAdvice` ile profil sayfasına hata mesajıyla döner. Menüdeki fotoğraf `NavigationAdvice`in eklediği sürüm numarasıyla istenir.
- `ProfileUpdateRequest.phone` isteğe bağlıdır, 05xx xxx xx xx biçimini `@Pattern` ile denetler; boş gelirse telefon silinir. Organizatör başvuru formu telefonu profilden hazır getirir.
- `AccountService.changePassword` sırasıyla mevcut şifreyi (`InvalidCurrentPasswordException`), yeni şifrenin eskisinden farkını (`SamePasswordException`) ve tekrarını (`PasswordMismatchException`) kontrol eder.
- Form sınıfları (`RegistrationRequest`, `ProfileUpdateRequest`, `PasswordChangeRequest`) Jakarta Validation ile alan kurallarını taşır: ad boş olamaz, e-posta biçimi, şifre 8-64 karakter.
- Servis istisnaları formda ilgili alanın hatası olarak gösterilir (`bindingResult.rejectValue`), sayfa `200` ile tekrar açılır.
- `AdminUserService.changeRole(userId, role, adminEmail)` ve `setLocked(userId, locked, adminEmail)` hedef kullanıcı admin kendisiyse `SelfModificationException`, olmayan kullanıcıda `UserNotFoundException` fırlatır.
- `AdminUserController` `role` parametresini `Role` enum'una bağlar; tanımsız değer `400` döner. İşlem sonrası `302 /admin/users` ve başarı ya da hata flash mesajı.
- Kullanıcılar sayfasında her satır ve buton kullanıcı id'sini taşır (`user-row-{id}`, `role-select-{id}`, `role-save-{id}`, `lock-{id}`, `unlock-{id}`); adminin kendi satırı "Sen" etiketiyle işaretlenir, rol ve kilit butonları orada devre dışıdır.
- `RegistrationRequest.kvkkAccepted` alanı `@AssertTrue` taşır; kayıt formundaki onay kutusu KVKK sayfasına bağlanır, işaretlenmezse kayıt yapılmaz.
- `OrganizerApplicationService.apply` yalnızca `USER` rolüne açıktır, bekleyen başvuru varken ya da il `Provinces` listesinde değilken `ApplicationException` fırlatır. `approve` rolü `ORGANIZER` yapar ve `UserSessions.end` ile oturumu kapatır; `reject` en az 10 karakter gerekçe ister. Sonuçlanmış başvuru değiştirilemez.
- Başvuru sayfası `/me/organizer-application` yalnızca `USER`, `/admin/applications` yalnızca `ADMIN` rolüne açıktır; satır ve butonlar başvuru id'sini taşır (`application-row-{id}`, `approve-{id}`, `reject-{id}`, `note-{id}`).
- Rol bazlı erişim `src/test/resources/yetki-matrisi.csv` içinde `rol, adres, beklenen durum` satırlarıyla tutulur.

## Kaçınılacaklar

- Şifreyi ya da özetini sayfaya, loga veya flash mesajına yazmak.
- E-posta benzersizliğini büyük küçük harfe duyarlı kontrol etmek.
- Adminin kendini kilitleyip sistemi yöneticisiz bırakması.
- Yetki kontrolünü controller içinde `if (rol == …)` ile yapmak; adres kuralı `SecurityConfig` içindedir.

## Çıktı

`UserService`, `AccountService`, `AdminUserService`, `OrganizerApplicationService`, `AuthController`, `AccountController`, `AdminUserController`, `OrganizerApplicationController`, `AdminApplicationController`, `OrganizerApplication` ve `UserAvatar` varlıkları ve depoları, `AvatarService`, `UploadLimitAdvice`, form sınıfları, istisnalar, `auth/register.html`, `user/profile.html`, `user/password.html`, `user/organizer-application.html`, `admin/users.html`, `admin/applications.html`, `yetki-matrisi.csv` satırları.

## Kabul kriterleri

- [ ] Modül belgesindeki birim, entegrasyon ve uçtan uca testlerin hepsi geçer.
- [ ] Kayıtlı e-postayla ikinci kayıt formda hata gösterir, veritabanına ikinci satır eklenmez.
- [ ] Veritabanında düz metin şifre yoktur.
- [ ] Kilitlenen kullanıcı doğru şifreyle giriş yapamaz (E2E).
- [ ] Müşteri başvurur, admin onaylar, müşteri yeniden girince organizatör panelini açar (E2E).
- [ ] Adı `.png` olan ama içi SVG olan dosya fotoğraf olarak kabul edilmez; yüklenen fotoğraf menüde görünür (E2E).
