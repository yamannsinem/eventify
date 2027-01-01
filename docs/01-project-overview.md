# 01 · Proje genel bakış

## Amaç

eventify, kullanıcıların etkinlik arayıp salon planından koltuk seçerek bilet alabildiği, kuponla indirim kullanabildiği, katıldığı etkinliği puanlayabildiği, sevdiği sanatçı ve kategorileri takip edip yeni etkinliklerden bildirim alabildiği bir web platformudur. Organizatörler kendi etkinliklerini yönetir, adminler bütün sistemi yönetir.

Projenin asıl odağı bu uygulamayı her commit'te otomatik testlerden geçiren, hata varsa deploy'u durduran bir CI/CD hattı ve gereksinimlerden test senaryosu üreten bir AI test ajanı kurmaktır.

- Ders: YDG – Yazılım Doğrulama ve Geçerleme, dönem sonu projesi
- Tür: Sunucu tarafında sayfa üreten (Spring MVC + Thymeleaf) web uygulaması ve küçük bir REST API

## Roller

| Rol | Sistemdeki adı | Yapabildikleri |
|---|---|---|
| Ziyaretçi | giriş yapmamış | Etkinlik arar, etkinlik ve sanatçı sayfalarını görür, kayıt olur, iletişim formu gönderir |
| Müşteri | `USER` | Koltuk seçer, kuponla öder, biletini iptal eder, siparişlerini görür, katıldığı etkinliği değerlendirir, sanatçı ve kategori takip eder, favori ekler, bildirim alır |
| Organizatör | `ORGANIZER` | Kendi etkinliklerini oluşturur, düzenler, siler; sanatçı ve mekan ekler; kendi satışlarını görür |
| Admin | `ADMIN` | Kullanıcıların rolünü değiştirir ve hesaplarını kilitler; kategori, kupon ve mesajları yönetir; tüm etkinlik ve satışları görür; yorum siler; işlem kaydını izler |

Roller birbirinden ayrıdır: bilet yalnızca müşteri hesabıyla alınır, organizatör paneline yalnızca organizatör, admin paneline yalnızca admin girer.

## Modüller

| Modül | Paket | Gereksinimler | Belge |
|---|---|---|---|
| Kullanıcı yönetimi | `com.eventify.user` | F-01 – F-04, G-01 | [user-management](modules/user-management.md) |
| Rol yönetimi | `com.eventify.user`, `config` | F-05, G-02 | [role-management](modules/role-management.md) |
| Etkinlik ve katalog | `com.eventify.event` | F-06 – F-10 | [event-catalog](modules/event-catalog.md) |
| Bilet ve rezervasyon | `com.eventify.ticket` | F-11 – F-14 | [ticketing](modules/ticketing.md) |
| Sipariş, ödeme ve kupon | `com.eventify.order` | F-21 – F-23 | [order-payment](modules/order-payment.md) |
| Değerlendirme | `com.eventify.review` | F-24 | [review](modules/review.md) |
| Takip ve bildirim | `com.eventify.follow` | F-16 – F-20, G-05 | [notification](modules/notification.md) |
| Paneller | `common.web`, `templates/*/dashboard` | — | [dashboard](modules/dashboard.md) |
| Raporlama | `com.eventify.ticket`, `com.eventify.audit` | F-15, F-25 | [reporting](modules/reporting.md) |
| İletişim ve destek | `com.eventify.contact` | D-01 | [contact-support](modules/contact-support.md) |

## Kapsam dışı

- Gerçek ödeme altyapısı; ödeme demo amaçlıdır, kart bilgisi istenmez.
- E-posta gönderimi; bildirimler uygulama içindedir.
- Bulut deploy; uygulama Jenkins'in çalıştığı bilgisayara yerel olarak deploy edilir.

## Başarı ölçütleri

- Her gereksinimin en az bir testi vardır ve AI ajanının izlenebilirlik matrisinde görünür.
- Pipeline'ın bütün aşamaları yeşildir; satır kapsamı en az %80, dal kapsamı en az %70'tir.
- Uygulamadaki her sayfa en az bir Selenium testinde açılır.
- Hatalı bir commit pipeline'ı durdurur ve deploy yapılmaz.

## İlgili prompt

[prompts/01-project-setup.md](prompts/01-project-setup.md)
