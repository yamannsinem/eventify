# Arayüz tasarım taslakları

Bu klasör, eventify arayüzünün son tasarımını içerir. HTML dosyaları uygulamadaki gerçek stil dosyasını
(`src/main/resources/static/css/app.css`) kullanır; tarayıcıda doğrudan açılabilir.

| Dosya | İçerik |
|---|---|
| `anasayfa-tam.html` | Etkinlik kartları ve yaklaşan etkinlik listesiyle birlikte ana sayfanın tamamı |
| `biletlerim.html` | Bilet koçanı görünümüyle Biletlerim sayfası |
| `ekranlar/` | Tüm sayfaların ekran görüntüleri (ana sayfa, giriş, kayıt, paneller, kullanıcı yönetimi, profil, şifre, 403) |

Taslaklardaki etkinlikler örnektir; Etkinlik modülü eklendiğinde veritabanından gelecektir.

## Renkler

| Ad | Kod | Kullanım |
|---|---|---|
| Siyah | `#111113` | Üst bar, koyu bölümler, metin |
| Pembe | `#ff4f8b` | Vurgu yazıları, USER rolü, hata uyarıları |
| Mercan | `#ff6a4d` | Butonlar, ADMIN rolü |
| Altın | `#f2b440` | Logo noktası, vurgu bandı, ORGANIZER rolü |
| Koyu gri | `#1a1a1d` | Desensiz bölümlerin zemini |
| Açık gri | `#f3f3f4` | Sayfa zemini, desenli bölümler |
| Beyaz | `#ffffff` | Kartlar ve formlar |

Kategoriler, adım numaraları ve panel kartları pembe, mercan ve altın arasında dönüşümlü renklenir (`c-pink`, `c-coral`, `c-gold` sınıfları).

Renkler `app.css` dosyasının başındaki `:root` bloğundan tek yerden değiştirilebilir.

## Yazı tipleri

- Başlıklar: **Bebas Neue**
- Metin: **Inter**

İki yazı tipi de SIL Open Font License ile projeye eklenmiştir (`static/fonts`).

## Desenler

| Desen | Kullanıldığı yer |
|---|---|
| Ses çubuğu (`pattern-eq`) | Kategoriler bölümü |
| Konfeti (`pattern-confetti`) | Giriş/kayıt formları, Biletlerim, 403 |
| Açık nokta (`pattern-dots-light`) | Panellerin içerik alanı, taslakta "Nasıl çalışır" |
| Koyu nokta (`pattern-dots-dark`) | Nasıl çalışır |

Kural: iki desenli bölüm art arda gelmez. Desensiz bölümler siyaha yakın koyu gri (`section-charcoal`, `#1a1a1d`) zemin kullanır; açık ve koyu bölümler dönüşümlü sıralanır.

## Fotoğraflar

Fotoğraflar Unsplash'ten alınmıştır, kaynakları `static/images/KAYNAKLAR.txt` dosyasındadır.
