# 02 · Fonksiyonel gereksinimler

Bu belge uygulamanın fonksiyonel gereksinimlerini, rollerini ve adreslerinin beklenen davranışını anlatır. Gereksinimlerin tek kaynağıdır: her modül belgesi (`modules/`) ve her geliştirme prompt'u (`prompts/`) buradaki kodlara bağlanır. AI test ajanı da test senaryolarını üretirken bu belgeyi kullanır.

## Roller

| Rol | Kod | Açıklama |
|---|---|---|
| Ziyaretçi | `ZIYARETCI` | Giriş yapmamış kişi. Etkinlikleri arar ve görüntüler. |
| Müşteri | `MUSTERI` | Kayıt olan herkes bu rolle başlar. Bilet alır, kupon kullanır, iptal eder, siparişlerini görür, katıldığı etkinliği değerlendirir, sanatçı ve kategori takip eder, bildirim alır. |
| Organizatör | `ORGANIZATOR` | Kendi etkinliklerini, sanatçıları ve mekanları yönetir, kendi satışlarını görür. |
| Admin | `ADMIN` | Kullanıcıları, kategorileri, kuponları ve mesajları yönetir, tüm etkinlikleri, satışları ve işlem kaydını görür, uygunsuz yorumları siler. Bilet alamaz, etkinlik oluşturamaz. |

## Gereksinimler

### Kullanıcı ve kimlik

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-01 | Kayıt olma | Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. Yeni hesap müşteri rolüyle açılır. |
| F-02 | Giriş ve çıkış | E-posta ve şifreyle giriş yapılır. Yanlış şifrede hata gösterilir. Kilitli hesap giriş yapamaz. |
| F-03 | Profil güncelleme | Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir. |
| F-04 | Şifre değiştirme | Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli. |
| F-05 | Kullanıcı yönetimi | Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez. |

### Etkinlik ve katalog

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-06 | Etkinlik arama | Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride yapılır. Şehir, kategori, tarih (bu akşam, yarın, hafta sonu) ve ücretsiz filtreleri vardır. |
| F-07 | Etkinlik ve sanatçı sayfası | Etkinlik sayfasında tarih, mekan, fiyat ve salon planı görünür. Olmayan etkinlik için 404 döner. Sanatçı sayfasında sanatçının yaklaşan etkinlikleri listelenir. |
| F-08 | Etkinlik yönetimi | Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. Bileti satılmış etkinlik silinemez. |
| F-09 | Katalog yönetimi | Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı olamaz, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez. |
| F-10 | REST API | `GET /api/events` yaklaşan etkinlikleri JSON döner ve arama filtrelerini kabul eder. `GET /api/events/{id}` tek etkinliği döner, yoksa 404 verir. Giriş gerektirmez. |

### Bilet ve rezervasyon

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-11 | Koltuk seçimi | Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. |
| F-12 | Geçici ayırma | Seçilen koltuklar 10 dakika müşteriye ayrılır. Süre dolunca koltuk başka müşteriye açılır. Aynı koltuk iki kişiye satılamaz. Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır, yani kendi ayırdığı koltuğu tekrar seçebilir. Başka müşterinin ayırdığı koltuk seçilemez. |
| F-13 | Ödeme | Demo ödeme ile ayrılan koltuklar bilete dönüşür, her biletin tekil kodu olur. Ayırma süresi dolmuşsa ödeme yapılamaz. |
| F-14 | Biletlerim ve iptal | Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır. |
| F-15 | Satış raporu | Organizatör kendi etkinliklerinin satılan bilet, doluluk ve gelirini görür. Admin tüm etkinliklerinkini görür. |

### Destek

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| D-01 | İletişim formu | Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Admin mesajları okur ve okundu olarak işaretler. |

### Takip ve bildirim

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-16 | Sanatçı takibi | Yalnızca müşteri takip eder. Aynı sanatçı ikinci kez takip edilse de tek kayıt olur. Sanatçı sayfasında takipçi sayısı görünür. Takip bırakılabilir. |
| F-17 | Kategori takibi | Müşteri kategori sayfasından kategoriyi takip eder ve bırakır. Takip ettikleri Takip ettiklerim sayfasında listelenir. |
| F-18 | Yeni etkinlik bildirimi | Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz. |
| F-19 | Favoriler | Müşteri etkinliği favoriye ekler, ikinci basışta çıkarır. Favoriler Favorilerim sayfasında listelenir. |
| F-20 | Kişisel akış | Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir. Ana sayfada ilk dördü görünür. |

### Sipariş, kupon ve değerlendirme

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-21 | Kupon yönetimi | Admin kupon oluşturur: kod 4-20 harf veya rakamdır ve büyük harfe çevrilerek saklanır, indirim %1-90, kullanım hakkı 1-1000 arasındadır, son geçerlilik tarihi bugünden önce olamaz. Aynı kod ikinci kez oluşturulamaz. Admin kuponu kapatıp yeniden açabilir. |
| F-22 | Kuponla ödeme | Müşteri ödeme sayfasında kupon kodu yazabilir, kod büyük küçük harf ayırmaz. Kupon her bilet fiyatından yüzde indirim yapar, indirim her bilette tam liraya aşağı yuvarlanır. Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon veya ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir. Başarılı ödemede kuponun kullanım sayısı 1 artar. |
| F-23 | Sipariş ve ödeme kaydı | Her başarılı ödeme bir sipariş (biletler, ara toplam, indirim, ödenen tutar) ve tekil `PAY-` referanslı bir ödeme kaydı oluşturur. Ödenen tutar 0 ise ödeme yöntemi Ücretsiz, değilse Kart olur. Bilet iptal edilince o biletin indirimli tutarı iade edilir; siparişte iptal edilmemiş bilet kaldıysa ödeme Kısmi iade, hepsi iptal edildiyse İade edildi olur. Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür. |
| F-24 | Etkinlik değerlendirme | Etkinlik başladıktan sonra o etkinliğe aktif (ödenmiş, iptal edilmemiş) bileti olan müşteri 1-5 puan ve isteğe bağlı en fazla 500 karakter yorum bırakır. Her müşteri bir etkinliği bir kez değerlendirir. Etkinlik sayfasında ortalama puan (bir ondalık) ve yorumlar en yeniden eskiye görünür, yorumcunun soyadı baş harfiyle kısaltılır. Müşteri kendi yorumunu, admin her yorumu silebilir. |
| F-25 | İşlem kaydı | Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez. |

### Güvenlik

| Kod | Gereksinim |
|---|---|
| G-01 | Şifreler BCrypt ile saklanır. |
| G-02 | Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir. |
| G-03 | Bütün POST formları CSRF anahtarı ister, anahtarsız istek 403 döner. |
| G-04 | Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez. |
| G-05 | Takip ve favori işlemlerinden sonra yalnızca site içi adrese yönlendirilir, dış siteye giden dönüş adresi yok sayılır. |

## Adresler ve beklenen davranış

Genel kurallar:

- Başarılı bir form işlemi `302` ile başka bir sayfaya yönlendirir.
- Form doğrulama hatasında aynı sayfa `200` ile hata mesajıyla tekrar gösterilir.
- İş kuralı ihlallerinde (dolu koltuk, biletli etkinliği silme gibi) `302` ile yönlendirilir ve sayfada hata mesajı gösterilir.
- Giriş yapmamış kişi korumalı bir adrese giderse `302` ile `/login` adresine yönlendirilir. Ziyaretçi korumalı adreslerde `403` almaz.
- Tablodaki "Diğer roller" giriş yapmış diğer rolleri anlatır, ziyaretçiyi kapsamaz.
- Rolün yetkisi yoksa `403` döner.
- Olmayan kayıt için `404` döner.
- Geçersiz parametre değeri gönderilirse (örneğin tanımsız bir rol ya da sayı yerine yazı) `400` döner. Bu kural yalnızca sayı, tarih veya sabit listeden seçilen parametreler (rol, işlem türü, id gibi) içindir. Serbest metin alanlarında (ad, açıklama, yorum, kupon kodu gibi) her değer metin olarak kabul edilir, rakamlardan oluşsa da `400` dönmez.

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /`, `/events`, `/events/{id}`, `/artists/{id}`, `/destek`, `/iletisim`, `/login`, `/register` | Herkes | `200` |
| `GET /api/events`, `/api/events/{id}` | Herkes | `200` JSON, olmayan id için `404` |
| `POST /register` (`fullName`, `email`, `password`, `confirmPassword`) | Ziyaretçi | Başarılı: `302 /login?registered`. Hatalı veya kullanılan e-posta: `200` |
| `POST /iletisim` (`name`, `email`, `subject`, `message`) | Herkes | Başarılı: `302 /iletisim`. Hatalı: `200` |
| `GET /me`, `/me/profile`, `/me/password` | Giriş yapmış herkes | `200` |
| `POST /me/password` (`currentPassword`, `newPassword`, `confirmNewPassword`) | Giriş yapmış herkes | Başarılı: `302 /me/password`. Yanlış mevcut şifre: `200` |
| `POST /events/{id}/hold` (`seats`, örneğin `A1`; birden fazla olabilir) | Müşteri | Başarılı: `302 /checkout/{id}`. Kural ihlali: `302 /events/{id}#koltuklar`. Diğer roller: `403` |
| `GET /checkout/{id}` | Müşteri | Ayrılmış koltuk varsa `200`, yoksa `302 /events/{id}` |
| `POST /checkout/{id}/pay` (isteğe bağlı `couponCode`) | Müşteri | Önce ayrılmış koltuk aranır. Ayırma yoksa: `302 /events/{id}`, kupon kodu ne olursa olsun. Ayırma varsa ve kupon geçersizse: `302 /checkout/{id}` ve hata mesajı, ödeme yapılmaz. Başarılı: `302 /tickets` |
| `POST /checkout/{id}/release` | Müşteri | `302 /events/{id}` |
| `GET /tickets` | Müşteri | `200`. Diğer roller: `403` |
| `POST /tickets/{ticketId}/cancel` | Müşteri | Kendi bileti: `302 /tickets`. Başkasının bileti: `403` |
| `GET /orders` | Müşteri | `200`, yalnızca kendi siparişleri. Organizatör ve admin: `403` |
| `POST /events/{id}/reviews` (`rating` 1-5, isteğe bağlı `comment`) | Müşteri | Her durumda `302 /events/{id}#yorumlar`. Başarılıysa yorum kaydedilir. Bilet yoksa, etkinlik başlamadıysa, ikinci yorumsa veya puan hatalıysa (1-5 dışı, boş ya da sayı olmayan; bu adres için 400 dönmez) yorum kaydedilmez ve hata mesajı gösterilir. Organizatör ve admin: `403` |
| `POST /reviews/{id}/delete` | Müşteri, admin | Kendi yorumu veya admin: `302 /events/{etkinlik id}#yorumlar`. Başkasının yorumu (müşteri): `403`. Olmayan yorum: `404`. Organizatör: `403` |
| `GET /following`, `/favorites`, `/notifications`, `/for-you` | Müşteri | `200`. Organizatör ve admin: `403` |
| `GET /artists/{id}/follow` | Müşteri | `302 /artists/{id}`. Ziyaretçi: `302 /login` |
| `POST /follow/artists/{id}`, `/follow/artists/{id}/remove` (isteğe bağlı `back`) | Müşteri | `302 /artists/{id}` veya site içi `back` adresi. Diğer roller: `403` |
| `POST /follow/categories/{id}`, `/follow/categories/{id}/remove` (isteğe bağlı `back`) | Müşteri | `302 /following` veya site içi `back` adresi. Diğer roller: `403` |
| `POST /favorites/{eventId}` (isteğe bağlı `back`) | Müşteri | Ekler veya çıkarır: `302 /events/{eventId}` veya site içi `back` adresi. Diğer roller: `403` |
| `GET /notifications/{id}/open` | Müşteri | Kendi bildirimi: `302 /events/{etkinlik id}`. Başkasının bildirimi: `403` |
| `POST /notifications/read-all` | Müşteri | `302 /notifications` |
| `GET /organizer`, `/organizer/events`, `/organizer/events/new`, `/organizer/artists`, `/organizer/venues`, `/organizer/sales` | Organizatör | `200`. Admin ve müşteri: `403` |
| `GET /organizer/events/{id}/edit` | Organizatör | Kendi etkinliği: `200`. Başkasının: `403` |
| `POST /organizer/events` (`title`, `description`, `categoryId`, `artistId`, `venueId`, `startsAt` `yyyy-MM-ddTHH:mm`, `price`, `imageName`) | Organizatör | Başarılı: `302 /organizer/events`. Hatalı (geçmiş tarih, negatif fiyat, boş ad): `200` |
| `POST /organizer/events/{id}/delete` | Organizatör | Kendi etkinliği: `302 /organizer/events`. Başkasının: `403` |
| `POST /organizer/artists` (`name`, `bio`) | Organizatör | Başarılı: `302 /organizer/artists`. Aynı isim veya boş ad: `200` |
| `POST /organizer/venues` (`name`, `city`, `rowCount`, `seatsPerRow`) | Organizatör | Başarılı: `302 /organizer/venues`. Sınır dışı değer: `200` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/coupons`, `/admin/logs` | Admin | `200`. Diğer roller: `403` |
| `POST /admin/users/{id}/role` (`role`: `ADMIN`, `ORGANIZER`, `USER`) | Admin | `302 /admin/users` |
| `POST /admin/users/{id}/lock`, `/admin/users/{id}/unlock` | Admin | `302 /admin/users` |
| `POST /admin/categories` (`name`, `imageName`) | Admin | Başarılı: `302 /admin/categories`. Aynı isim: `200` |
| `POST /admin/categories/{id}/delete` | Admin | `302 /admin/categories` |
| `POST /admin/events/{id}/delete` | Admin | `302 /admin/events` |
| `POST /admin/coupons` (`code`, `discountPercent`, `maxUses`, `validUntil` `yyyy-MM-dd`) | Admin | Başarılı: `302 /admin/coupons`. Aynı kod, sınır dışı değer veya geçmiş tarih: `200` |
| `POST /admin/coupons/{id}/deactivate`, `/admin/coupons/{id}/activate` | Admin | `302 /admin/coupons`. Olmayan kupon: `404` |
| `GET /admin/logs?action=...` (`ROLE_CHANGED`, `USER_LOCKED`, `USER_UNLOCKED`, `CATEGORY_CREATED`, `CATEGORY_DELETED`, `EVENT_DELETED`, `COUPON_CREATED`, `COUPON_ACTIVATED`, `COUPON_DEACTIVATED`, `REVIEW_DELETED`) | Admin | `200`. Tanımsız işlem türü: `400` |
