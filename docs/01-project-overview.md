# 01 · Proje genel bakış

## Amaç

eventify, kullanıcıların etkinlik arayıp salon planından koltuk seçerek bilet alabildiği, sevdiği sanatçı ve kategorileri takip edip yeni etkinliklerden bildirim alabildiği bir web platformudur. Organizatörler kendi etkinliklerini yönetir, adminler bütün sistemi yönetir.

Projenin asıl odağı bu uygulamayı her commit'te otomatik testlerden geçiren, hata varsa deploy'u durduran bir CI/CD hattı ve gereksinimlerden test senaryosu üreten bir AI test ajanı kurmaktır.

- Ders: YDG – Yazılım Doğrulama ve Geçerleme, dönem sonu projesi
- Tür: Sunucu tarafında sayfa üreten (Spring MVC + Thymeleaf) web uygulaması ve küçük bir REST API

## Roller

| Rol | Sistemdeki adı | Yapabildikleri |
|---|---|---|
| Ziyaretçi | giriş yapmamış | Etkinlik arar, etkinlik ve sanatçı sayfalarını görür, kayıt olur, iletişim formu gönderir |
| Müşteri | `USER` | Koltuk seçer, öder, biletini iptal eder, sanatçı ve kategori takip eder, favori ekler, bildirim alır |
| Organizatör | `ORGANIZER` | Kendi etkinliklerini oluşturur, düzenler, siler; sanatçı ve mekan ekler; kendi satışlarını görür |
| Admin | `ADMIN` | Kullanıcıların rolünü değiştirir ve hesaplarını kilitler; kategori ve mesajları yönetir; tüm etkinlik ve satışları görür |

Roller birbirinden ayrıdır: bilet yalnızca müşteri hesabıyla alınır, organizatör paneline yalnızca organizatör, admin paneline yalnızca admin girer.

## Modüller

Uygulama dört modülden ve küçük bir destek bölümünden oluşur. Her modülün kendi paketi, sayfaları ve testleri vardır.

| Modül | Paket | Gereksinimler | Belge |
|---|---|---|---|
| Kullanıcı ve roller | `com.eventify.user`, `config`, `common.web` | F-01 – F-05, G-01 – G-03, G-06, G-07 | [user-management](modules/user-management.md) |
| Etkinlik ve katalog | `com.eventify.event` | F-06 – F-10 | [event-catalog](modules/event-catalog.md) |
| Bilet ve satış | `com.eventify.ticket` | F-11 – F-15 | [ticketing](modules/ticketing.md) |
| Takip ve bildirim | `com.eventify.follow` | F-16 – F-20, G-05 | [notification](modules/notification.md) |
| İletişim ve destek | `com.eventify.contact` | D-01 | [contact-support](modules/contact-support.md) |

G-04 (başkasının kaydına dokunamama) bütün modüllerde geçerlidir; her modül kendi kaydının sahipliğini serviste kontrol eder.

Veritabanında 14 tablo vardır ([04-database-design.md](04-database-design.md)).

## Kapsam dışı

- Gerçek ödeme altyapısı; ödeme demo amaçlıdır, kart bilgisi istenmez.
- E-posta gönderimi; bildirimler uygulama içindedir.
- Bulut deploy; uygulama Jenkins'in çalıştığı bilgisayara yerel olarak deploy edilir.

## Başarı ölçütleri

- Her gereksinimin en az bir testi vardır ve AI ajanının izlenebilirlik matrisinde görünür.
- Pipeline'ın bütün aşamaları yeşildir; satır kapsamı en az %85, dal kapsamı en az %75'tir.
- Uygulamadaki her sayfa en az bir Selenium testinde açılır.
- Hatalı bir commit pipeline'ı durdurur ve deploy yapılmaz.

## İlgili prompt

[prompts/01-project-setup.md](prompts/01-project-setup.md)
