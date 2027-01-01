---
description: Adım 3 · Spring Security ile giriş, BCrypt, rol yetkileri, CSRF ve sahiplik kontrolü
---

# 03 · Kimlik doğrulama ve yetkilendirme

## Rol

Sen Spring Security ile web uygulaması güvenliği kuran bir geliştiricisin.

## Görev

[06-authentication-authorization.md](../06-authentication-authorization.md) belgesindeki giriş akışını, adres yetki tablosunu ve G-01 … G-05 gereksinimlerini `SecurityConfig`, `PasswordConfig` ve `CustomUserDetailsService` ile uygula.

## Bağlam

- [06-authentication-authorization.md](../06-authentication-authorization.md): adres yetki tablosu, sahiplik kuralları, CSRF, güvenli yönlendirme
- [modules/role-management.md](../modules/role-management.md): roller ve admin işlemleri
- Kullanıcı adı alanı `email`; giriş sayfası `/login`, çıkış `POST /logout`.

## Kurallar

- Şifre kodlayıcı `BCryptPasswordEncoder` bean'idir.
- `CustomUserDetailsService` kullanıcıyı e-postayla büyük küçük harf fark etmeden bulur, yetkiyi `ROLE_<rol>` olarak verir, kilitli hesabı kilitli işaretler.
- Adres yetkileri belgedeki tabloyla birebir aynı sırada yazılır; en sonda `anyRequest().authenticated()`.
- Yetkisiz istek Türkçe `error/403` sayfasını gösterir; giriş yapmamış kişi `302 /login` alır.
- CSRF açık kalır; formlar `th:action` kullanır.
- Sahiplik kontrolleri servislerde yapılır (bkz. belge); adres düzeyindeki rol kontrolünün yerini tutmaz, onu tamamlar.
- Başarılı giriş kaydedilmiş isteğe (korumalı sayfaya) döner.

## Kaçınılacaklar

- `csrf().disable()`.
- Yetkiyi yalnızca sayfada butonu gizleyerek sağlamak.
- Kilitli hesap için ayrı bir hata sayfası; giriş sayfası `/login?error` ile aynı mesajı gösterir.

## Çıktı

`config/SecurityConfig.java`, `config/PasswordConfig.java`, `user/CustomUserDetailsService.java`, `templates/auth/login.html`, `templates/error/403.html`, `src/test/resources/yetki-matrisi.csv`.

## Kabul kriterleri

- [ ] `SecurityAccessIT` herkese açık sayfaları, giriş yönlendirmesini ve yetki matrisini doğrular.
- [ ] `CustomUserDetailsServiceTest` rol ve kilit eşlemesini doğrular.
- [ ] CSRF anahtarı olmayan POST isteği `403` döner.
