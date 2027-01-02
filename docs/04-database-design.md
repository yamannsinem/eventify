# 04 · Veritabanı tasarımı

PostgreSQL üzerinde **14 tablo** vardır. Tablolar JPA varlıklarından `ddl-auto: update` ile oluşur; elle yazılmış DDL yoktur.

## Tablolar

| Modül | Tablo | Varlık | Önemli alanlar ve kısıtlar |
|---|---|---|---|
| Kullanıcı | `users` | `User` | ad soyad, e-posta (tekil, küçük harf), BCrypt şifre özeti, rol (`USER`, `ORGANIZER`, `ADMIN`), kilit, isteğe bağlı telefon (05xx xxx xx xx) |
| | `user_avatars` | `UserAvatar` | kullanıcı (tekil, bire bir), görsel türü (JPG, PNG, WebP), görsel verisi (`bytea`, en fazla 2 MB), güncellenme zamanı |
| | `organizer_applications` | `OrganizerApplication` | başvuran müşteri, organizasyon adı, telefon, il (81 il listesi), web adresi, açıklama (30-1000 karakter), durum (`PENDING`, `APPROVED`, `REJECTED`), admin notu, başvuru ve karar zamanı |
| Etkinlik ve katalog | `categories` | `Category` | ad (tekil), görsel |
| | `artists` | `Artist` | ad (tekil), biyografi |
| | `venues` | `Venue` | ad, şehir (81 il listesinden), sıra sayısı (1-26), sıradaki koltuk (1-40) |
| | `events` | `Event` | ad, açıklama, kategori, sanatçı, mekan, organizatör, başlangıç zamanı, standart fiyat (0-100000 TL), isteğe bağlı 1. ve 2. kategori fiyatı, görsel |
| Bilet | `tickets` | `Ticket` | etkinlik, sahip, koltuk, durum (`HELD`, `PAID`, `CANCELLED`), fiyat, ayırma bitişi, tekil bilet kodu, tekil `seat_lock` |
| Takip ve bildirim | `artist_follows` | `ArtistFollow` | takipçi + sanatçı tekil |
| | `category_follows` | `CategoryFollow` | takipçi + kategori tekil |
| | `favorites` | `Favorite` | sahip + etkinlik tekil |
| | `notifications` | `Notification` | alıcı, etkinlik, mesaj, okundu, zaman |
| | `waitlist_entries` | `WaitlistEntry` | müşteri + etkinlik tekil, kayıt zamanı |
| Destek | `contact_messages` | `ContactMessage` | ad, e-posta, konu, mesaj (en az 10 karakter), okundu |

## İlişkiler

```mermaid
erDiagram
    USERS ||--o{ ORGANIZER_APPLICATIONS : "başvuru"
    USERS ||--o| USER_AVATARS : "fotoğraf"
    USERS ||--o{ EVENTS : "organizatör"
    CATEGORIES ||--o{ EVENTS : "kategori"
    ARTISTS ||--o{ EVENTS : "sanatçı"
    VENUES ||--o{ EVENTS : "mekan"
    USERS ||--o{ TICKETS : "sahibi"
    EVENTS ||--o{ TICKETS : "koltuk"
    USERS ||--o{ ARTIST_FOLLOWS : "takipçi"
    ARTISTS ||--o{ ARTIST_FOLLOWS : "takip"
    USERS ||--o{ CATEGORY_FOLLOWS : "takipçi"
    CATEGORIES ||--o{ CATEGORY_FOLLOWS : "takip"
    USERS ||--o{ FAVORITES : "sahibi"
    EVENTS ||--o{ FAVORITES : "favori"
    USERS ||--o{ NOTIFICATIONS : "alıcı"
    EVENTS ||--o{ NOTIFICATIONS : "etkinlik"
    USERS ||--o{ WAITLIST_ENTRIES : "bekleyen"
    EVENTS ||--o{ WAITLIST_ENTRIES : "bekleme"
```

`contact_messages` tablosu diğer tablolara bağlı değildir.

## Kurallar

- Aynı koltuk aynı etkinlikte iki aktif bilete dönüşemez: servis dolu koltuğu reddeder, `seat_lock` tekil sütunu da ikinci kaydı engeller. Bilet iptal edilince kilit boşalır.
- Kullanıcı veya etkinlik silinince bağlı takip, favori, bildirim, bekleme listesi, profil fotoğrafı ve organizatör başvurusu satırları veritabanında zincirleme silinir (`@OnDelete`). Bileti satılmış etkinlik ise silinemez (iş kuralı).
- Para tutarları tam sayı TL'dir. Salon sıralara göre üçe bölünür: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalan sıralar standart fiyattır. Kategori fiyatı boşsa standart fiyat kullanılır. Biletin fiyatı koltuk ayrılırken koltuğun kategorisine göre yazılır.
- Bir müşterinin aynı anda tek bekleyen organizatör başvurusu olabilir (servis kuralı).
- Profil fotoğrafının türü dosya adına değil içeriğin ilk baytlarına bakılarak belirlenir; yeni fotoğraf eskisinin yerine yazılır.
- Bekleme listesine yalnızca tükenmiş ve henüz başlamamış etkinlikte girilir. Bir bilet iptal edilince listedeki herkese bildirim gider ve etkinliğin listesi boşalır.
- Enum alanlar metin olarak saklanır (`EnumType.STRING`).

## Test verisi

- Entegrasyon ve E2E testleri H2 üzerinde çalışır, her test kendi verisini kurar ve `@BeforeEach` içinde temizler.
- AI ajanı kendi test verisini kurar ve her senaryodan önce H2'nin anlık görüntüsünü geri yükler.

## İlgili prompt

[prompts/02-database-implementation.md](prompts/02-database-implementation.md)
