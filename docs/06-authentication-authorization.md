# 06 · Kimlik doğrulama ve yetkilendirme

## Kimlik doğrulama

- Giriş formu `/login`; kullanıcı adı alanı `email`, şifre alanı `password`. Başarılı girişte kullanıcı önce gitmek istediği korumalı sayfaya, yoksa ana sayfaya döner. Hatalı girişte `/login?error`.
- Kayıt formu `/register`; yeni hesap her zaman `USER` rolüyle açılır. E-posta boşlukları silinip küçük harfe çevrilerek saklanır.
- Şifreler BCrypt ile saklanır (`config/PasswordConfig`) — **G-01**.
- Kilitli hesap doğru şifreyle de giriş yapamaz: `CustomUserDetailsService` hesabı kilitli olarak işaretler — **F-02**.
- Çıkış `/logout` (POST), sonra `/login?logout`.
- **Giriş deneme sınırı (G-06):** `LoginAttempts` hatalı giriş olaylarını (`AuthenticationFailureBadCredentialsEvent`) e-posta başına sayar. Üst üste 5 hatalı denemeden sonra `LoginAttemptFilter` o e-postayla gelen giriş isteklerini 15 dakika boyunca doğrulamaya sokmadan `/login?blocked` adresine yönlendirir. Başarılı giriş sayacı sıfırlar.
- **Oturum kapatma (G-07):** Açık oturumlar `SessionRegistry` içinde tutulur. Admin bir kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde `UserSessions.end(e-posta)` o kullanıcının bütün oturumlarını sonlandırır; kullanıcı sonraki istekte `/login?expired` adresine yönlenir ve yeni rolüyle yeniden giriş yapar.
- E-postasını değiştiren kullanıcının oturumu kapanır, yeni e-postayla yeniden giriş yapar — **F-03**.

## Yetkilendirme

Rol kontrolü `config/SecurityConfig` içinde adres düzeyinde yapılır — **G-02**:

| Adres | Yetki |
|---|---|
| `/`, `/login`, `/register`, `/error`, `/403`, `/destek`, `/iletisim`, `/kvkk`, statik dosyalar, `/actuator/health` | herkes |
| `GET /events`, `/events/*`, `/artists/*`, `/api/events`, `/api/events/*` | herkes |
| `/events/*/hold`, `/events/*/buy`, `/checkout/**`, `/tickets/**` | `USER` |
| `/artists/*/follow`, `/follow/**` (`/follow/waitlist/*` bekleme listesi dahil), `/following`, `/favorites/**`, `/notifications/**`, `/for-you` | `USER` |
| `/me/organizer-application` | `USER` |
| `/admin/**` (`/admin/applications` dahil) | `ADMIN` |
| `/organizer/**` | `ORGANIZER` |
| diğer adresler (`/me/**`, `/me/avatar` dahil …) | giriş yapmış herkes |

- Giriş yapmamış kişi korumalı adrese giderse `302 /login` alır, `403` almaz.
- Rolü yetmeyen kullanıcı Türkçe `403` sayfası (`error/403`) görür.
- Tam matris `src/test/resources/yetki-matrisi.csv` dosyasındadır: 30 sayfanın her biri giriş yapmamış kişi (`ANONIM`), müşteri, organizatör ve admin için ayrı satırdır (120 satır). `SecurityAccessIT` satır satır doğrular.

## Güvenlik başlıkları (G-08)

`SecurityConfig` her cevaba `Content-Security-Policy` ekler: `script-src 'self'` (satır içi betik yok, ilk betik `js/erken.js` dosyasında), `form-action 'self'`, `frame-ancestors 'none'`, `object-src 'none'`. Sayfa görsellerinin `style` özniteliği kullandığı için `style-src` satır içi stile izin verir. `Referrer-Policy: strict-origin-when-cross-origin` de eklenir.

## Sahiplik kontrolü

Aynı roldeki iki kullanıcı birbirinin kaydına dokunamaz — **G-04**. Bu kontrol serviste yapılır, çünkü adres düzeyinde iki müşteri ayırt edilemez:

| Kayıt | Kural | Nerede |
|---|---|---|
| Etkinlik | Organizatör yalnızca kendi etkinliğini düzenler ve siler; admin her etkinliği siler | `EventService` |
| Bilet | Müşteri yalnızca kendi biletini iptal eder | `TicketService` |
| Bildirim | Müşteri yalnızca kendi bildirimini açar | `NotificationService` |
| Bekleme listesi | Müşteri yalnızca kendi kaydından çıkar | `WaitlistService` |
| Profil fotoğrafı | `GET /me/avatar` yalnızca giriş yapan kullanıcının kendi fotoğrafını döner, adreste kullanıcı numarası yoktur | `AvatarService` |
| Admin hesabı | Admin kendi rolünü değiştiremez ve kendini kilitleyemez | `AdminUserService` |

## CSRF

Bütün POST formları CSRF anahtarı taşır; Thymeleaf `th:action` ile anahtarı kendiliğinden ekler. Anahtarsız POST isteği `403` döner — **G-03**. `/403` sayfası herkese açıktır; böylece giriş yapmamış kişi de giriş sayfasına değil Türkçe "Erişim engellendi" sayfasına düşer. `SecurityAccessIT.postWithoutCsrf_isForbidden` bunu giriş yapmamış ve giriş yapmış kullanıcı için doğrular.

## Güvenli yönlendirme

Takip ve favori işlemlerinden sonra `back` parametresi yalnızca `/` ile başlıyor, `//` ile başlamıyor ve içinde ters eğik çizgi, boşluk, kontrol karakteri ya da kodlanmış eğik çizgi (`%2F`, `%5C`) yoksa kullanılır; aksi halde yok sayılır ve varsayılan sayfaya dönülür — **G-05**.

## Gizli bilgiler

- Veritabanı şifresi, demo kullanıcı şifreleri ve LLM anahtarı `.env` dosyasındadır; `.env` `.gitignore` içindedir.
- Jenkins'te LLM anahtarı Secret text kimlik bilgisi olarak saklanır, konsolda maskelenir.

## İlgili prompt

[prompts/03-authentication.md](prompts/03-authentication.md)
