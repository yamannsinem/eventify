---
description: Adım 5 · Roller, admin kullanıcı yönetimi ve rol bazlı erişim (F-05, G-02)
---

# 05 · Rol yönetimi

## Rol

Sen yetkilendirme ve yönetim paneli geliştiren bir backend geliştiricisisin.

## Görev

Adminin kullanıcıların rolünü değiştirmesini, hesaplarını kilitleyip açmasını sağlayan servisi ve sayfayı yaz; rol bazlı erişimi yetki matrisiyle doğrulanabilir hale getir.

## Bağlam

- Modül belgesi: [modules/role-management.md](../modules/role-management.md)
- Güvenlik: [06-authentication-authorization.md](../06-authentication-authorization.md)
- İşlem kaydı: [modules/reporting.md](../modules/reporting.md) (`AuditService.record`)

## Kurallar

- `AdminUserService.changeRole(userId, role, adminEmail)` ve `setLocked(userId, locked, adminEmail)` hedef kullanıcı admin kendisiyse `SelfModificationException` fırlatır, olmayan kullanıcıda `UserNotFoundException`.
- Her başarılı işlem `AuditService.record` ile yazılır: `ROLE_CHANGED` (`e-posta: ESKİ → YENİ`), `USER_LOCKED`, `USER_UNLOCKED`.
- Controller `role` parametresini `Role` enum'una bağlar; tanımsız değer `400` döner.
- İşlem sonrası `302 /admin/users` ve başarı ya da hata flash mesajı.
- Kullanıcılar sayfasında her satır ve buton kullanıcı id'sini taşır (`user-row-{id}`, `role-select-{id}`, `role-save-{id}`, `lock-{id}`, `unlock-{id}`); adminin kendi satırı "Sen" etiketiyle işaretlenir, rol ve kilit butonları orada devre dışıdır.
- Rol bazlı erişim `src/test/resources/yetki-matrisi.csv` içinde `adres, rol, beklenen durum` satırlarıyla tutulur.

## Kaçınılacaklar

- Adminin kendini kilitleyip sistemi yöneticisiz bırakması.
- Yetki kontrolünü controller içinde `if (rol == …)` ile yapmak; adres kuralı `SecurityConfig` içindedir.

## Çıktı

`AdminUserService`, `AdminUserController`, `SelfModificationException`, `admin/users.html`, `yetki-matrisi.csv` satırları.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer.
- [ ] Kilitlenen kullanıcı doğru şifreyle giriş yapamaz (E2E).
- [ ] Rol değişikliği ve kilitleme işlem kaydında görünür.
