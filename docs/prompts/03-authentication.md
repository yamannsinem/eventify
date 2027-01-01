---
description: Adım 3 · Spring Security ile giriş, BCrypt, rol yetkileri, CSRF, sahiplik kontrolü, giriş deneme sınırı ve oturum kapatma
---

# 03 · Kimlik doğrulama ve yetkilendirme

## Rol

Sen Spring Security ile web uygulaması güvenliği kuran bir geliştiricisin.

## Görev

[06-authentication-authorization.md](../06-authentication-authorization.md) belgesindeki giriş akışını, adres yetki tablosunu ve G-01 … G-07 gereksinimlerini `SecurityConfig`, `PasswordConfig` ve `CustomUserDetailsService` ile uygula.

## Bağlam

- [06-authentication-authorization.md](../06-authentication-authorization.md): adres yetki tablosu, sahiplik kuralları, CSRF, güvenli yönlendirme
- [modules/user-management.md](../modules/user-management.md): roller ve admin işlemleri
- Kullanıcı adı alanı `email`; giriş sayfası `/login`, çıkış `POST /logout`.

## Kurallar

- Şifre kodlayıcı `BCryptPasswordEncoder` bean'idir.
- `CustomUserDetailsService` kullanıcıyı e-postayla büyük küçük harf fark etmeden bulur, yetkiyi `ROLE_<rol>` olarak verir, kilitli hesabı kilitli işaretler.
- Adres yetkileri belgedeki tabloyla birebir aynı sırada yazılır; en sonda `anyRequest().authenticated()`.
- Yetkisiz istek Türkçe `error/403` sayfasını gösterir; giriş yapmamış kişi korumalı sayfada `302 /login` alır. `/403` adresi herkese açıktır, böylece giriş yapmamış kişinin CSRF'siz isteği de giriş sayfasına değil 403 sayfasına düşer.
- CSRF açık kalır; formlar `th:action` kullanır.
- Sahiplik kontrolleri servislerde yapılır (bkz. belge); adres düzeyindeki rol kontrolünün yerini tutmaz, onu tamamlar.
- Başarılı giriş kaydedilmiş isteğe (korumalı sayfaya) döner.
- `LoginAttempts` hatalı giriş olaylarını e-posta başına sayar (büyük küçük harf ve boşluk fark etmez); 5 hatalı denemeden sonra `LoginAttemptFilter` `UsernamePasswordAuthenticationFilter`'dan önce çalışıp o e-postayı 15 dakika `302 /login?blocked` ile geri çevirir. Saat `Clock` bean'inden alınır.
- Oturumlar `SessionRegistry` ile izlenir (`maximumSessions(-1)`, `expiredUrl("/login?expired")`, `HttpSessionEventPublisher`). Admin kullanıcıyı kilitleyince ya da rolünü değiştirince `UserSessions.end(e-posta)` o kullanıcının oturumlarını sonlandırır.

## Kaçınılacaklar

- `csrf().disable()`.
- Yetkiyi yalnızca sayfada butonu gizleyerek sağlamak.
- Kilitli hesap için ayrı bir hata sayfası; giriş sayfası `/login?error` ile aynı mesajı gösterir.
- Giriş deneme sınırını veritabanına yazmak ya da filtreyi `@Component` yapıp iki kez kaydetmek.

## Çıktı

`config/SecurityConfig.java`, `config/PasswordConfig.java`, `config/LoginAttemptFilter.java`, `user/CustomUserDetailsService.java`, `user/LoginAttempts.java`, `user/UserSessions.java`, `templates/auth/login.html`, `templates/error/403.html`, `src/test/resources/yetki-matrisi.csv`.

## Kabul kriterleri

- [ ] `SecurityAccessIT` herkese açık sayfaları, giriş yönlendirmesini ve yetki matrisini doğrular.
- [ ] `CustomUserDetailsServiceTest` rol ve kilit eşlemesini doğrular.
- [ ] CSRF anahtarı olmayan POST isteği `403` döner.
- [ ] `LoginAttemptsTest`, `UserSessionsTest`, `AuthFlowIT.fiveFailedLogins_blockTheEmail` ve `AdminUserManagementIT.lockAndRoleChange_endActiveSessions` geçer.
