# 04 · Veritabanı tasarımı

PostgreSQL üzerinde **11 tablo** vardır. Tablolar JPA varlıklarından `ddl-auto: update` ile oluşur; elle yazılmış DDL yoktur.

## Tablolar

| Modül | Tablo | Varlık | Önemli alanlar ve kısıtlar |
|---|---|---|---|
| Kullanıcı | `users` | `User` | ad soyad, e-posta (tekil, küçük harf), BCrypt şifre özeti, rol (`USER`, `ORGANIZER`, `ADMIN`), kilit |
| Etkinlik ve katalog | `categories` | `Category` | ad (tekil), görsel |
| | `artists` | `Artist` | ad (tekil), biyografi |
| | `venues` | `Venue` | ad, şehir, sıra sayısı (1-26), sıradaki koltuk (1-40) |
| | `events` | `Event` | ad, açıklama, kategori, sanatçı, mekan, organizatör, başlangıç zamanı, fiyat (0-100000 TL), görsel |
| Bilet | `tickets` | `Ticket` | etkinlik, sahip, koltuk, durum (`HELD`, `PAID`, `CANCELLED`), fiyat, ayırma bitişi, tekil bilet kodu, tekil `seat_lock` |
| Takip ve bildirim | `artist_follows` | `ArtistFollow` | takipçi + sanatçı tekil |
| | `category_follows` | `CategoryFollow` | takipçi + kategori tekil |
| | `favorites` | `Favorite` | sahip + etkinlik tekil |
| | `notifications` | `Notification` | alıcı, etkinlik, mesaj, okundu, zaman |
| Destek | `contact_messages` | `ContactMessage` | ad, e-posta, konu, mesaj (en az 10 karakter), okundu |

## İlişkiler

```mermaid
erDiagram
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
```

`contact_messages` tablosu diğer tablolara bağlı değildir.

## Kurallar

- Aynı koltuk aynı etkinlikte iki aktif bilete dönüşemez: servis dolu koltuğu reddeder, `seat_lock` tekil sütunu da ikinci kaydı engeller. Bilet iptal edilince kilit boşalır.
- Kullanıcı veya etkinlik silinince bağlı takip, favori ve bildirim satırları veritabanında zincirleme silinir (`@OnDelete`). Bileti satılmış etkinlik ise silinemez (iş kuralı).
- Para tutarları tam sayı TL'dir.
- Enum alanlar metin olarak saklanır (`EnumType.STRING`).

## Test verisi

- Entegrasyon ve E2E testleri H2 üzerinde çalışır, her test kendi verisini kurar ve `@BeforeEach` içinde temizler.
- AI ajanı kendi test verisini kurar ve her senaryodan önce H2'nin anlık görüntüsünü geri yükler.

## İlgili prompt

[prompts/02-database-implementation.md](prompts/02-database-implementation.md)
