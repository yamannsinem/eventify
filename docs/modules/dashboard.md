# Modül · Paneller

## Amaç

Her rolün giriş noktası olan panel sayfaları (Hesabım, Organizatör paneli, Admin paneli), ortak üst menü, rol bazlı kullanıcı menüsü ve bildirim zili.

## İş kuralları

- `/me` giriş yapmış herkese, `/organizer` yalnızca organizatöre, `/admin` yalnızca admine açılır.
- Panel kartları o rolün sayfalarına gider: admin kullanıcılar, kategoriler, etkinlikler, mesajlar, satışlar, kuponlar ve işlem kaydı; organizatör etkinlikler, sanatçılar, mekanlar ve satışlar.
- Kullanıcı menüsündeki linkler role göre değişir; organizatör ve admin linkleri yalnızca o rolde görünür.
- Zil ve okunmamış bildirim sayısı her sayfaya `NavigationAdvice` ile eklenir, yalnızca müşteride görünür.
- Ziyaretçi menüde "Giriş yap" ve "Kayıt ol" görür.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /me`, `/me/profile`, `/me/password` | Giriş yapmış herkes | `200` |
| `GET /organizer`, `/organizer/events`, `/organizer/events/new`, `/organizer/artists`, `/organizer/venues`, `/organizer/sales` | Organizatör | `200`. Admin ve müşteri: `403` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/coupons`, `/admin/logs` | Admin | `200`. Diğer roller: `403` |

## Sayfalar

`templates/fragments/layout.html`, `templates/index.html`, `templates/user/dashboard.html`, `templates/organizer/dashboard.html`, `templates/admin/dashboard.html`

## Sınıflar

Paket: `com.eventify.common.web`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `NavigationAdvice` |
| Controller | `PageController` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Entegrasyon** (2)

- [`NavigationMenuIT.anonymousUser_seesLoginLinks`](../../.github/prompts/NavigationMenuIT/anonymousUser_seesLoginLinks.prompt.md) · — · Giriş yapmayan kullanıcı menüde Giriş yap ve Kayıt ol görür
- [`NavigationMenuIT.userMenu_showsLinksByRole`](../../.github/prompts/NavigationMenuIT/userMenu_showsLinksByRole.prompt.md) · — · Kullanıcı menüsündeki panel linkleri role göre değişir

## İlgili prompt

[prompts/13-ui-pages.md](../prompts/13-ui-pages.md)
