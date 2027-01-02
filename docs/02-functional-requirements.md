# 02 · Fonksiyonel gereksinimler

Bu belge uygulamanın fonksiyonel gereksinimlerini, rollerini ve adreslerinin beklenen davranışını anlatır. Gereksinimlerin tek kaynağıdır: her modül belgesi (`modules/`) ve her geliştirme prompt'u (`prompts/`) buradaki kodlara bağlanır. AI test ajanı da test senaryolarını üretirken bu belgeyi kullanır.

## Roller

| Rol | Kod | Açıklama |
|---|---|---|
| Ziyaretçi | `ZIYARETCI` | Giriş yapmamış kişi. Etkinlikleri arar ve görüntüler. |
| Müşteri | `MUSTERI` | Kayıt olan herkes bu rolle başlar. Bilet alır, iptal eder, sanatçı ve kategori takip eder, bildirim alır. Organizatör olmak için başvurabilir. |
| Organizatör | `ORGANIZATOR` | Kendi etkinliklerini, sanatçıları ve mekanları yönetir, kendi satışlarını görür. Müşteri hesabıyla başvurup admin onayıyla bu role geçer. |
| Admin | `ADMIN` | Kullanıcıları, kategorileri, mesajları ve organizatör başvurularını yönetir, tüm etkinlikleri ve satışları görür. Bilet alamaz, etkinlik oluşturamaz. Admin rolü başvuruyla alınamaz, yalnızca başka bir admin verir. |

## Gereksinimler

### Kullanıcı ve kimlik

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-01 | Kayıt olma | Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. KVKK aydınlatma metninin okunduğu onaylanmadan kayıt yapılmaz. Yeni hesap müşteri rolüyle açılır. |
| F-02 | Giriş ve çıkış | E-posta ve şifreyle giriş yapılır. Yanlış şifrede hata gösterilir. Kilitli hesap giriş yapamaz. |
| F-03 | Profil güncelleme | Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir. |
| F-04 | Şifre değiştirme | Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli. |
| F-05 | Kullanıcı yönetimi | Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez. |
| F-21 | Organizatör başvurusu | Müşteri Hesabım sayfasından organizasyon adı, telefon (05xx xxx xx xx), 81 il listesinden il, isteğe bağlı web adresi ve 30-1000 karakterlik açıklamayla organizatör olmak için başvurur. Aynı anda tek bekleyen başvurusu olabilir; organizatör ve admin başvuramaz. Admin onaylarsa kullanıcı organizatör olur ve açık oturumu kapanır. Admin reddederse en az 10 karakterlik gerekçe yazar, müşteri gerekçeyi görür ve yeniden başvurabilir. Sonuçlanmış başvuru yeniden karara bağlanamaz. |
| F-22 | Profil fotoğrafı ve telefon | Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür. |

### Etkinlik ve katalog

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-06 | Etkinlik arama | Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur. |
| F-07 | Etkinlik ve sanatçı sayfası | Etkinlik sayfasında tarih, mekan, fiyat ve salon planı görünür; fiyat kategorisi olan etkinlikte koltuklar kategorisine göre renklenir ve kategorilerin sıraları ile fiyatları gösterilir. Olmayan etkinlik için 404 döner. Sanatçı sayfasında sanatçının yaklaşan etkinlikleri listelenir. |
| F-08 | Etkinlik yönetimi | Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. İsteğe bağlı olarak ön sıralar (1. kategori) ve orta sıralar (2. kategori) için ayrı fiyat girilebilir. Bileti satılmış etkinlik silinemez. |
| F-09 | Katalog yönetimi | Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı ya da kategori olamaz (büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır), mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez. |
| F-10 | REST API | `GET /api/events` yaklaşan etkinlikleri JSON döner ve arama filtrelerini kabul eder. `GET /api/events/{id}` tek etkinliği döner, yoksa 404 verir. Giriş gerektirmez. |

### Bilet ve rezervasyon

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-11 | Koltuk seçimi | Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. Salon sıralara göre üç fiyat kategorisine ayrılır: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalanı 3. kategori (standart fiyat). Her koltuğun fiyatı kategorisinden gelir, fiyatı girilmemiş kategori standart fiyatı kullanır; ödeme tutarı seçilen koltukların fiyatları toplamıdır. |
| F-12 | Geçici ayırma | Seçilen koltuklar 10 dakika müşteriye ayrılır. Süre dolunca koltuk başka müşteriye açılır. Aynı koltuk iki kişiye satılamaz. Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır, yani kendi ayırdığı koltuğu tekrar seçebilir. Başka müşterinin ayırdığı koltuk seçilemez. |
| F-13 | Ödeme | Demo ödeme ile ayrılan koltuklar bilete dönüşür, her biletin tekil kodu olur. Ayırma süresi dolmuşsa ödeme yapılamaz. |
| F-14 | Biletlerim ve iptal | Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır. |
| F-15 | Satış raporu | Organizatör kendi etkinliklerinin satılan bilet, doluluk ve gelirini görür. Admin tüm etkinliklerinkini görür. |

### Destek

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| D-01 | İletişim formu | Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Gönderilince form yerine "Mesajın iletildi" onay paneli çıkar. Admin mesajları okur ve okundu olarak işaretler. |
| D-02 | KVKK aydınlatma metni | 6698 sayılı Kanun kapsamındaki aydınlatma metni (veri sorumlusu, işlenen veriler, amaçlar, hukuki sebepler, aktarım, saklama, haklar, başvuru yolu, çerezler) herkese açık `/kvkk` sayfasındadır; footer, destek sayfası ve kayıt formundan bağlantı verilir. |

### Takip ve bildirim

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-16 | Sanatçı takibi | Yalnızca müşteri takip eder. Aynı sanatçı ikinci kez takip edilse de tek kayıt olur. Sanatçı sayfasında takipçi sayısı görünür. Takip bırakılabilir. |
| F-17 | Kategori takibi | Müşteri kategori sayfasından kategoriyi takip eder ve bırakır. Takip ettikleri Takip ettiklerim sayfasında listelenir. |
| F-18 | Yeni etkinlik bildirimi | Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz. |
| F-19 | Favoriler | Müşteri etkinliği favoriye ekler, ikinci basışta çıkarır. Favoriler Favorilerim sayfasında listelenir. |
| F-20 | Kişisel akış | Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir. Ana sayfada ilk beşi görünür. |
| F-23 | Bekleme listesi | Müşteri tükenen ve henüz başlamamış etkinlikte bekleme listesine girer. Boş koltuk varken ya da satış kapanmışken giremez, ikinci kez girse de tek kayıt olur. Bir bilet iptal edilince listedeki herkese "koltuk açıldı" bildirimi gider ve etkinliğin listesi boşalır. Müşteri listeden çıkabilir, bekleme listeleri Takip ettiklerim sayfasında görünür. Organizatör ve admin listeye giremez. |

### Güvenlik

| Kod | Gereksinim |
|---|---|
| G-01 | Şifreler BCrypt ile saklanır. |
| G-02 | Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir. |
| G-03 | Bütün POST formları CSRF anahtarı ister, anahtarsız istek 403 döner ve giriş yapmamış kişiye de Türkçe "Erişim engellendi" sayfası gösterilir. |
| G-04 | Kullanıcı başkasına ait bilet, etkinlik veya bildirim üzerinde işlem yapamaz (403). |
| G-05 | Takip ve favori işlemlerinden sonra yalnızca site içi adrese yönlendirilir, dış siteye giden dönüş adresi yok sayılır. Ters eğik çizgi, boşluk ya da kontrol karakteri, kodlanmış eğik çizgi (`%2F`, `%5C`) içeren dönüş adresi de yok sayılır. |
| G-06 | Aynı e-postayla üst üste 5 hatalı giriş yapılırsa o e-postayla 15 dakika giriş yapılamaz (`302 /login?blocked`), doğru şifre de kabul edilmez. Başarılı giriş hatalı deneme sayısını sıfırlar. |
| G-07 | Admin bir kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde o kullanıcının açık oturumları hemen kapanır; kullanıcı bir sonraki istekte `302 /login?expired` alır. |
| G-08 | Her cevap içerik güvenlik politikası (CSP) başlığı taşır: betik yalnızca sitenin kendi dosyalarından yüklenir, satır içi betik yoktur, formlar yalnızca siteye gönderilir, site başka bir sitede çerçeve içinde açılamaz. |

## Adresler ve beklenen davranış

Genel kurallar:

- Başarılı bir form işlemi `302` ile başka bir sayfaya yönlendirir.
- Form doğrulama hatasında aynı sayfa `200` ile hata mesajıyla tekrar gösterilir.
- İş kuralı ihlallerinde (dolu koltuk, biletli etkinliği silme gibi) `302` ile yönlendirilir ve sayfada hata mesajı gösterilir.
- Giriş yapmamış kişi korumalı bir adrese giderse `302` ile `/login` adresine yönlendirilir. Ziyaretçi korumalı adreslerde `403` almaz.
- Tablodaki "Diğer roller" giriş yapmış diğer rolleri anlatır, ziyaretçiyi kapsamaz.
- Rolün yetkisi yoksa `403` döner.
- Olmayan kayıt için `404` döner.
- Geçersiz parametre değeri gönderilirse (örneğin tanımsız bir rol ya da sayı yerine yazı) `400` döner. Bu kural yalnızca sayı, tarih veya sabit listeden seçilen parametreler (rol, id gibi) içindir. Serbest metin alanlarında (ad, açıklama, mesaj gibi) her değer metin olarak kabul edilir, rakamlardan oluşsa da `400` dönmez.

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /`, `/events`, `/events/{id}`, `/artists/{id}`, `/destek`, `/iletisim`, `/kvkk`, `/login`, `/register` | Herkes | `200` |
| `GET /events` (`q`, `city`, `category`, `when`: `today`, `tomorrow`, `weekend`, `week`, `month`, `nextmonth`, `range`; `from`, `to` `yyyy-MM-dd`; `free`; `page`, 0'dan başlar, sayfa başına 12) | Herkes | `200`. Geçersiz tarih: `400` |
| `GET /api/events`, `/api/events/{id}` | Herkes | `200` JSON, olmayan id için `404` |
| `POST /login` (`email`, `password`) | Ziyaretçi | Başarılı: `302` önce gidilmek istenen sayfaya ya da `/`. Hatalı şifre veya kilitli hesap: `302 /login?error`. 5 hatalı denemeden sonra: `302 /login?blocked` |
| `POST /register` (`fullName`, `email`, `password`, `confirmPassword`, `kvkkAccepted=true`) | Ziyaretçi | Başarılı: `302 /login?registered`. Hatalı, kullanılan e-posta veya KVKK onayı yok: `200` |
| `POST /iletisim` (`name`, `email`, `subject`, `message`) | Herkes | Başarılı: `302 /iletisim`. Hatalı: `200` |
| `GET /me`, `/me/profile`, `/me/password` | Giriş yapmış herkes | `200` |
| `POST /me/profile` (`fullName`, `email`, isteğe bağlı `phone`) | Giriş yapmış herkes | Başarılı: `302 /me/profile`. E-posta değişirse oturum kapanır: `302 /login?emailChanged`. Hatalı alan: `200` |
| `POST /me/password` (`currentPassword`, `newPassword`, `confirmNewPassword`) | Giriş yapmış herkes | Başarılı: `302 /me/password`. Yanlış mevcut şifre: `200` |
| `GET /me/avatar` | Giriş yapmış herkes | Fotoğraf varsa `200` ve görsel, yoksa `404` |
| `POST /me/avatar` (`photo`, çok parçalı form) | Giriş yapmış herkes | `302 /me/profile`. Görsel olmayan ya da 2 MB'tan büyük dosyada aynı adrese hata mesajıyla döner |
| `POST /me/avatar/remove` | Giriş yapmış herkes | `302 /me/profile` |
| `GET /me/organizer-application` | Müşteri | `200`. Organizatör ve admin: `403` |
| `POST /me/organizer-application` (`organizationName`, `phone`, `city`, `website`, `description`) | Müşteri | Başarılı: `302 /me/organizer-application`. Hatalı alan veya bekleyen başvuru varken: `200` |
| `POST /events/{id}/hold` (`seats`, örneğin `A1`; birden fazla olabilir) | Müşteri | Başarılı: `302 /checkout/{id}`. Kural ihlali: `302 /events/{id}#koltuklar`. Diğer roller: `403` |
| `GET /checkout/{id}` | Müşteri | Ayrılmış koltuk varsa `200`, yoksa `302 /events/{id}` |
| `POST /checkout/{id}/pay` | Müşteri | Başarılı: `302 /tickets`. Ayırma yoksa: `302 /events/{id}` |
| `POST /checkout/{id}/release` | Müşteri | `302 /events/{id}` |
| `GET /tickets` | Müşteri | `200`. Diğer roller: `403` |
| `POST /tickets/{ticketId}/cancel` | Müşteri | Kendi bileti: `302 /tickets`. Başkasının bileti: `403` |
| `GET /following`, `/favorites`, `/notifications`, `/for-you` | Müşteri | `200`. Organizatör ve admin: `403` |
| `GET /artists/{id}/follow` | Müşteri | `302 /artists/{id}`. Ziyaretçi: `302 /login` |
| `POST /follow/artists/{id}`, `/follow/artists/{id}/remove` (isteğe bağlı `back`) | Müşteri | `302 /artists/{id}` veya site içi `back` adresi. Diğer roller: `403` |
| `POST /follow/categories/{id}`, `/follow/categories/{id}/remove` (isteğe bağlı `back`) | Müşteri | `302 /following` veya site içi `back` adresi. Diğer roller: `403` |
| `POST /favorites/{eventId}` (isteğe bağlı `back`) | Müşteri | Ekler veya çıkarır: `302 /events/{eventId}` veya site içi `back` adresi. Diğer roller: `403` |
| `GET /notifications/{id}/open` | Müşteri | Kendi bildirimi: `302 /events/{etkinlik id}`. Başkasının bildirimi: `403` |
| `POST /notifications/read-all` | Müşteri | `302 /notifications` |
| `POST /follow/waitlist/{eventId}` | Müşteri | `302 /events/{eventId}`. Boş koltuk varken ya da satış kapalıyken hata mesajı. Diğer roller: `403` |
| `POST /follow/waitlist/{eventId}/remove` (isteğe bağlı `back`) | Müşteri | `302 /events/{eventId}` veya site içi `back` adresi |
| `GET /organizer`, `/organizer/events`, `/organizer/events/new`, `/organizer/artists`, `/organizer/venues`, `/organizer/sales` | Organizatör | `200`. Admin ve müşteri: `403` |
| `GET /organizer/events/{id}/edit` | Organizatör | Kendi etkinliği: `200`. Başkasının: `403` |
| `POST /organizer/events` (`title`, `description`, `categoryId`, `artistId`, `venueId`, `startsAt` `yyyy-MM-ddTHH:mm`, `price`, isteğe bağlı `frontPrice` ve `middlePrice`, `imageName`) | Organizatör | Başarılı: `302 /organizer/events`. Hatalı (geçmiş tarih, negatif fiyat, boş ad): `200` |
| `POST /organizer/events/{id}/delete` | Organizatör | Kendi etkinliği: `302 /organizer/events`. Başkasının: `403` |
| `POST /organizer/artists` (`name`, `bio`) | Organizatör | Başarılı: `302 /organizer/artists`. Aynı isim veya boş ad: `200` |
| `POST /organizer/venues` (`name`, `city`, `rowCount`, `seatsPerRow`) | Organizatör | Başarılı: `302 /organizer/venues`. Sınır dışı değer veya 81 ilden biri olmayan şehir: `200` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/applications` | Admin | `200`. Diğer roller: `403` |
| `POST /admin/applications/{id}/approve` | Admin | `302 /admin/applications`; başvuran organizatör olur. Sonuçlanmış başvuruda hata mesajı |
| `POST /admin/applications/{id}/reject` (`note`, en az 10 karakter) | Admin | `302 /admin/applications`; gerekçe kısaysa başvuru bekler ve hata mesajı gösterilir |
| `POST /admin/users/{id}/role` (`role`: `ADMIN`, `ORGANIZER`, `USER`) | Admin | `302 /admin/users` |
| `POST /admin/users/{id}/lock`, `/admin/users/{id}/unlock` | Admin | `302 /admin/users` |
| `POST /admin/categories` (`name`, `imageName`) | Admin | Başarılı: `302 /admin/categories`. Aynı isim: `200` |
| `POST /admin/categories/{id}/delete` | Admin | `302 /admin/categories` |
| `POST /admin/events/{id}/delete` | Admin | `302 /admin/events` |
