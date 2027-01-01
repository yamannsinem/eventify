# 05 · Arayüz ve kullanıcı deneyimi

Ayrıntılı tasarım notları ve ekran görüntüleri [tasarim/README.md](tasarim/README.md) ve [tasarim/ekranlar](tasarim/ekranlar) içindedir. Bu belge sayfa üretirken uyulacak kuralları toplar.

## Genel görünüm

- Koyu tema. Renkler `static/css/app.css` dosyasındaki `:root` değişkenlerinden gelir: zemin `--bg #0d0d10`, kart `--bg-2 #141418`, metin `--text #f3f3f5`, vurgu `--pink #ff4f8b`, buton `--coral #ff6a4d`, logo ve şerit `--gold #f2b440`.
- Başlık yazı tipi **Bebas Neue**, metin yazı tipi **Inter**. İkisi de projeyle birlikte gelir (`static/fonts`), internetten yüklenmez.
- Kullanıcı akışı Biletix örnek alınarak kurulmuştur: üstte arama ve kategori çubuğu, sağda giriş ya da kullanıcı menüsü, etkinlikten bilete kısa bir akış.
- Sayfalar mobilde tek sütuna iner (`tasarim/ekranlar/08-mobil-anasayfa.jpg`).

## Sayfa düzeni

Her sayfa `fragments/layout.html` içindeki ortak düzeni kullanır:

| Bölge | İçerik |
|---|---|
| Üst menü | Logo, arama kutusu, kategori çubuğu; ziyaretçide `nav-login` ve `nav-register`, giriş yapmış kullanıcıda `user-menu` |
| Bildirim zili | Yalnızca müşteride, `nav-bell`; okunmamış bildirim sayısı pembe rozet olarak görünür |
| Kullanıcı menüsü | `user-menu-toggle` ile açılır, linkler role göre değişir (aşağıdaki tablo) |
| Flash mesajları | `flash-success`, `flash-error`, `flash-info` |
| Panel başlığı | Panel ve liste sayfalarında `panel-title` |
| Footer | Keşfet, Hesap ve Destek linkleri (`footer-faq`, `footer-contact`) |

## Role göre menü

| Rol | Menüdeki linkler |
|---|---|
| Müşteri | `menu-tickets` Biletlerim, `menu-orders` Siparişlerim, `menu-for-you` Senin için, `menu-following` Takip ettiklerim, `menu-favorites` Favorilerim |
| Organizatör | `menu-organizer` Organizatör paneli, `menu-my-events` Etkinliklerim, `menu-sales` Satışlarım |
| Admin | `menu-admin` Admin paneli, `menu-users` Kullanıcılar, `menu-all-events` Tüm etkinlikler, `menu-coupons` Kuponlar, `menu-logs` İşlem kaydı |
| Hepsi | `menu-account` Hesabım, `menu-profile` Profil, `menu-password` Şifre, çıkış |

Sayfa içindeki butonlar da role göre gösterilir; ama gizlemek yetki kontrolünün yerini tutmaz (bkz. [06-authentication-authorization.md](06-authentication-authorization.md)).

## Sayfalar

| Alan | Sayfalar (`templates/`) |
|---|---|
| Herkese açık | `index`, `events/list`, `events/detail`, `events/artist`, `support/destek`, `support/iletisim`, `auth/login`, `auth/register` |
| Müşteri | `tickets/checkout`, `tickets/list`, `orders/list`, `follow/following`, `follow/favorites`, `follow/notifications`, `follow/for-you` |
| Hesap | `user/dashboard`, `user/profile`, `user/password` |
| Organizatör | `organizer/dashboard`, `organizer/events`, `organizer/event-form`, `organizer/artists`, `organizer/venues`, `organizer/sales` |
| Admin | `admin/dashboard`, `admin/users`, `admin/categories`, `admin/events`, `admin/messages`, `admin/coupons`, `admin/logs` |
| Hata | `error/403`, `error` (404 ve diğerleri, Türkçe) |

## Etkileşim kuralları

- Başarılı form işlemi başka bir sayfaya yönlendirir ve yeşil flash mesajı gösterir (Post/Redirect/Get).
- Form doğrulama hatası aynı sayfada, ilgili alanın altında Türkçe mesajla gösterilir; girilen değerler korunur.
- İş kuralı hatası (dolu koltuk, geçersiz kupon, biletli etkinliği silme) kırmızı flash mesajıyla önceki sayfaya döner.
- Salon planı mekanın sıra ve koltuk sayısından çizilir; boş koltuk koyu, seçilen sarı, dolu koltuk gri görünür.
- Ödeme sayfasında 10 dakikadan geriye sayan süre vardır; süre bitince ödeme butonu kapanır.
- Bütün metinler Türkçedir; para `₺` ile, tarih gün ve ay adıyla gösterilir.

## Test edilebilirlik

- Selenium'un tıklayacağı ya da okuyacağı her öğenin sabit ve anlamlı bir `id` değeri olur: `seat-A1`, `hold-button`, `checkout-total`, `cancel-{biletId}`, `status-{biletId}`, `lock-{kullanıcıId}`.
- Listelerde satır id'leri kaydın id'sini taşır, böylece test doğru satırı seçer.
- Animasyonlar "hareketi azalt" ayarında kapanır; E2E testleri Chrome'u bu ayarla (`--force-prefers-reduced-motion`) çalıştırır.

## İlgili prompt

[prompts/13-ui-pages.md](prompts/13-ui-pages.md)
