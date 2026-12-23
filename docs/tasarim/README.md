# Arayüz tasarımı

Bu klasör eventify arayüzünün güncel tasarımını anlatır. Ekran görüntüleri `ekranlar/` klasöründe, sonraki modüller için hazırlanan taslak sayfalar bu klasördeki HTML dosyalarındadır. Taslaklar uygulamanın gerçek stil dosyasını (`src/main/resources/static/css/app.css`) kullanır, tarayıcıda doğrudan açılabilir.

## Genel yaklaşım

- Bütün sayfalar koyu temadadır. Bölümler arasında keskin renk geçişi yoktur, sayfa arka planında hafif yeşil ve sarı bir ışık vardır.
- Biletix'in kullanıcı akışı örnek alınmıştır: üstte arama ve kategori çubuğu, sağda giriş ya da kullanıcı menüsü, etkinlikten bilete giden sade bir akış. Logo, renkler, yazılar ve görseller projeye özeldir.

## Renkler

Bütün renkler `app.css` dosyasının başındaki `:root` bloğunda tanımlıdır, tek yerden değiştirilebilir.

| Değişken | Kod | Kullanım |
|---|---|---|
| `--bg` | `#0d0d10` | Sayfa zemini |
| `--bg-2` | `#141418` | Kartlar, tablolar, formlar |
| `--bg-3` | `#1b1b21` | Giriş kutuları, üzerine gelinen satırlar |
| `--text` | `#f3f3f5` | Ana metin |
| `--pink` | `#ff4f8b` | Vurgu yazıları, hata ve "Yeni" etiketleri |
| `--coral` | `#ff6a4d` | Butonlar, odaklanan giriş kutusu |
| `--gold` | `#f2b440` | Logo noktası, ana sayfadaki şerit |

Panel kartları ve kategoriler pembe, mercan ve altın arasında dönüşümlü renklenir (`c-pink`, `c-coral`, `c-gold`).

## Yazı tipleri

- Başlıklar: **Bebas Neue**
- Metin: **Inter**

İki yazı tipi de SIL Open Font License ile projeye eklenmiştir (`static/fonts`), internetten yüklenmez.

## Bileşenler

| Bileşen | Açıklama |
|---|---|
| Üst menü | Logo, arama kutusu, sabit kategori çubuğu. Giriş yapmamış kullanıcı "Giriş yap" ve "Kayıt ol" görür. |
| Kullanıcı menüsü | Giriş yapınca sağ üstte ad ve baş harf görünür. Açılan menüdeki linkler role göre değişir: müşteri "Biletlerim", "Senin için", "Takip ettiklerim" ve "Favorilerim", organizatör "Organizatör paneli", "Etkinliklerim" ve "Satışlarım", admin "Admin paneli", "Kullanıcılar" ve "Tüm etkinlikler" görür. |
| Bildirim zili | Yalnızca müşteri görür, kullanıcı menüsünün solundadır. Okunmamış bildirim varsa üstünde pembe sayı çıkar. Bildirimler sayfasında okunmamış bildirimin solunda pembe nokta vardır, açılan bildirim soluklaşır. |
| Takip ve favori butonları | Sanatçı sayfasında takipçi sayısı ve "Takip et", etkinlik sayfasında "Sanatçıyı takip et" ve "Favorilere ekle", kategori sayfasında "Bu kategoriyi takip et". Takip edilince buton "✓ Takip ediliyor" olur. Giriş yapmamış ziyaretçi "Takip etmek için giriş yap" görür. |
| Giriş ve kayıt | Ayrı sayfa yerine sağdan açılan bir çekmecedir. Arkadaki ana sayfa bulanıklaşır, solda logo görünür. Çarpı, bulanık alana tıklamak ya da Esc ile kapanır. |
| Paneller | Üstte fotoğraflı başlık bandı, altında kartlar. |
| Etkinlik kartı | Kategori fotoğrafı, üzerinde gün ve ay kutusu, altında kategori, etkinlik adı, mekan ve fiyat. Ana sayfada, arama sonuçlarında, sanatçı sayfasında, Favorilerim ve Senin için sayfalarında aynı kart kullanılır. |
| Arama çubuğu | Ana sayfada metin, şehir ve tarih; etkinlikler sayfasında bunlara ek olarak kategori seçilir. Altındaki çiplerle tek tıkla "Bu akşam", "Yarın", "Hafta sonu" ve "Ücretsiz" filtrelenir. |
| Salon planı | Etkinlik sayfasında, mekanın sıra ve koltuk sayısına göre otomatik çizilir. Üstte sahne, her sıranın iki yanında sıra harfi bulunur. Boş koltuk koyu, seçilen sarı, dolu koltuk gri görünür. Müşteri koltuğa tıklayarak seçer, seçilen koltuklar ve toplam tutar sağdaki bilet kutusunda anında güncellenir. |
| Ödeme ekranı | Seçilen koltuklar, toplam tutar ve 10 dakikadan geriye sayan süre. Süre bitince ödeme butonu kapanır. |
| Bilet kartı | Biletlerim sayfasında, sol kenarı renkli, sağında koparılabilir koçan görünümlü kart. Bilet kodu, koltuk ve durum etiketi gösterilir; iptal edilen bilet soluk görünür. |
| Ayarlar listesi | Hesabım sayfası, gruplara ayrılmış alt alta satırlardan oluşur: Hesap bilgileri, Biletler ve takip, Yönetim (yalnızca organizatör ve admin), Oturum. Tıklanabilir satırların sağında ok işareti vardır. |
| Hata sayfaları | 403 için ayrı sayfa, 404 ve diğer hatalar için Türkçe ortak hata sayfası. |
| Footer | Keşfet, Hesap ve Destek bağlantıları, en altta "Design by Sinem Yaman". |

## Animasyonlar

- Sayfalar arasında kısa bir geçiş vardır (View Transitions).
- Aşağı kaydırdıkça kartlar hafifçe yukarı kayarak belirir (`.reveal` sınıfı, `static/js/app.js`).
- Giriş ve kayıt çekmecesi sağdan kayarak açılır.

Bilgisayarında "hareketi azalt" ayarı açık olan kullanıcıda animasyonların hepsi kapanır. Selenium testleri de Chrome'u bu ayarla çalıştırır, böylece testler animasyonların bitmesini beklemez.

## Ekran görüntüleri

| Dosya | Sayfa |
|---|---|
| `01-anasayfa.jpg` | Ana sayfa |
| `02-giris.jpg` | Giriş çekmecesi |
| `03-kayit.jpg` | Kayıt çekmecesi, hatalı form |
| `04-admin-paneli.jpg` | Admin paneli |
| `05-organizator-paneli.jpg` | Organizatör paneli |
| `06-hesabim.jpg` | Hesabım (ayarlar listesi) |
| `07-erisim-engellendi.jpg` | 403 sayfası |
| `08-mobil-anasayfa.jpg` | Ana sayfanın mobil görünümü |
| `09-taslak-anasayfa-tam.jpg` | Etkinlik kartlı ana sayfa taslağı |
| `10-taslak-biletlerim.jpg` | Biletlerim taslağı |
| `11-admin-kullanicilar.jpg` | Kullanıcı yönetimi |
| `12-profil.jpg` | Profilim |
| `13-sifre.jpg` | Şifre değiştirme, hatalı mevcut şifre |
| `14-kullanici-menusu.jpg` | Organizatörün kullanıcı menüsü |
| `15-destek.jpg` | Destek sayfası |
| `16-iletisim.jpg` | İletişim formu |
| `17-sayfa-bulunamadi.jpg` | 404 sayfası |
| `18-admin-mesajlar.jpg` | Admin mesajlar sayfası |
| `19-etkinlikler.jpg` | Etkinlikler sayfası, Konser kategorisi |
| `20-etkinlik-detay.jpg` | Etkinlik detayı ve salon planı |
| `21-organizator-etkinlikler.jpg` | Organizatörün etkinlik listesi |
| `22-etkinlik-formu.jpg` | Yeni etkinlik formu, eksik alan hataları |
| `23-admin-kategoriler.jpg` | Kategori yönetimi, kullanımdaki kategori silinemiyor |
| `24-koltuk-secimi.jpg` | Müşterinin koltuk seçimi |
| `25-odeme.jpg` | Ödeme ekranı ve geri sayım |
| `26-biletlerim.jpg` | Biletlerim |
| `27-satis-raporu.jpg` | Organizatör satış raporu |
| `28-admin-etkinlikler.jpg` | Admin, tüm organizatörlerin etkinlikleri |
| `29-spor-kategorisi.jpg` | Spor kategorisi, etkinliklere özel fotoğraflar |
| `30-bildirimler.jpg` | Bildirimler, zilde okunmamış sayısı |
| `31-takip-ettiklerim.jpg` | Takip edilen sanatçılar ve kategoriler |
| `32-senin-icin.jpg` | Ana sayfadaki Senin için bölümü |

## Fotoğraflar

Fotoğraflar Unsplash'ten alınmıştır, kaynakları `static/images/KAYNAKLAR.txt` dosyasındadır.
