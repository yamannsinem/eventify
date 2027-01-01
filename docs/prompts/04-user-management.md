---
description: Adım 4 · Kayıt, giriş, profil, şifre, roller ve admin kullanıcı yönetimi (F-01 – F-05, G-01, G-02)
---

# 04 · Kullanıcı ve roller

## Rol

Sen Spring MVC ve Spring Security ile hesap ve yetki yönetimi geliştiren bir backend geliştiricisisin.

## Görev

Ziyaretçinin kayıt olmasını, giriş yapmasını, giriş yapmış kullanıcının profilini ve şifresini güncellemesini, adminin kullanıcıların rolünü değiştirip hesaplarını kilitlemesini sağlayan servisleri, controller'ları ve sayfaları yaz.

## Bağlam

- Modül belgesi: [modules/user-management.md](../modules/user-management.md) (gereksinimler, iş kuralları, adresler, sınıflar, testler)
- Güvenlik: [06-authentication-authorization.md](../06-authentication-authorization.md)
- Önceki adımlar: [02-database-implementation.md](02-database-implementation.md), [03-authentication.md](03-authentication.md)

## Kurallar

- `UserService.register` e-postayı kırpıp küçük harfe çevirir, şifre ile tekrarını karşılaştırır, e-posta kullanılıyorsa `EmailAlreadyUsedException` fırlatır, şifreyi `PasswordEncoder` ile özetler ve `USER` rolüyle kaydeder.
- `AccountService.updateProfile` başka hesabın e-postasına geçişi reddeder; e-posta değiştiyse controller oturumu kapatıp giriş sayfasına yönlendirir.
- `AccountService.changePassword` sırasıyla mevcut şifreyi (`InvalidCurrentPasswordException`), yeni şifrenin eskisinden farkını (`SamePasswordException`) ve tekrarını (`PasswordMismatchException`) kontrol eder.
- Form sınıfları (`RegistrationRequest`, `ProfileUpdateRequest`, `PasswordChangeRequest`) Jakarta Validation ile alan kurallarını taşır: ad boş olamaz, e-posta biçimi, şifre 8-64 karakter.
- Servis istisnaları formda ilgili alanın hatası olarak gösterilir (`bindingResult.rejectValue`), sayfa `200` ile tekrar açılır.
- `AdminUserService.changeRole(userId, role, adminEmail)` ve `setLocked(userId, locked, adminEmail)` hedef kullanıcı admin kendisiyse `SelfModificationException`, olmayan kullanıcıda `UserNotFoundException` fırlatır.
- `AdminUserController` `role` parametresini `Role` enum'una bağlar; tanımsız değer `400` döner. İşlem sonrası `302 /admin/users` ve başarı ya da hata flash mesajı.
- Kullanıcılar sayfasında her satır ve buton kullanıcı id'sini taşır (`user-row-{id}`, `role-select-{id}`, `role-save-{id}`, `lock-{id}`, `unlock-{id}`); adminin kendi satırı "Sen" etiketiyle işaretlenir, rol ve kilit butonları orada devre dışıdır.
- Rol bazlı erişim `src/test/resources/yetki-matrisi.csv` içinde `rol, adres, beklenen durum` satırlarıyla tutulur.

## Kaçınılacaklar

- Şifreyi ya da özetini sayfaya, loga veya flash mesajına yazmak.
- E-posta benzersizliğini büyük küçük harfe duyarlı kontrol etmek.
- Adminin kendini kilitleyip sistemi yöneticisiz bırakması.
- Yetki kontrolünü controller içinde `if (rol == …)` ile yapmak; adres kuralı `SecurityConfig` içindedir.

## Çıktı

`UserService`, `AccountService`, `AdminUserService`, `AuthController`, `AccountController`, `AdminUserController`, form sınıfları, istisnalar, `auth/register.html`, `user/profile.html`, `user/password.html`, `admin/users.html`, `yetki-matrisi.csv` satırları.

## Kabul kriterleri

- [ ] Modül belgesindeki birim, entegrasyon ve uçtan uca testlerin hepsi geçer.
- [ ] Kayıtlı e-postayla ikinci kayıt formda hata gösterir, veritabanına ikinci satır eklenmez.
- [ ] Veritabanında düz metin şifre yoktur.
- [ ] Kilitlenen kullanıcı doğru şifreyle giriş yapamaz (E2E).
