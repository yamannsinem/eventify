---
description: Adım 4 · Kayıt, giriş, profil ve şifre değiştirme (F-01 – F-04, G-01)
---

# 04 · Kullanıcı yönetimi

## Rol

Sen Spring MVC ve Spring Security ile hesap yönetimi geliştiren bir backend geliştiricisisin.

## Görev

Ziyaretçinin kayıt olmasını, giriş yapmasını, giriş yapmış kullanıcının profilini ve şifresini güncellemesini sağlayan servisleri, controller'ları ve sayfaları yaz.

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
- Başarılı kayıt `302 /login?registered`, başarılı şifre değişikliği `302 /me/password` ile yeşil mesaj gösterir.

## Kaçınılacaklar

- Şifreyi ya da özetini sayfaya, loga veya flash mesajına yazmak.
- E-posta benzersizliğini büyük küçük harfe duyarlı kontrol etmek.

## Çıktı

`UserService`, `AccountService`, `AuthController`, `AccountController`, form sınıfları, istisnalar, `auth/register.html`, `user/profile.html`, `user/password.html`.

## Kabul kriterleri

- [ ] Modül belgesindeki birim, entegrasyon ve uçtan uca testlerin hepsi geçer.
- [ ] Kayıtlı e-postayla ikinci kayıt formda hata gösterir, veritabanına ikinci satır eklenmez.
- [ ] Veritabanında düz metin şifre yoktur.
