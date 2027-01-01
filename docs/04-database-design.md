# 04 · Veritabanı tasarımı

PostgreSQL üzerinde **16 tablo** vardır. Tablolar JPA varlıklarından `ddl-auto: update` ile oluşur; elle yazılmış DDL yoktur.

## Tablolar

| Alan | Tablo | Varlık | Önemli alanlar ve kısıtlar |
|---|---|---|---|
| Kullanıcı | `users` | `User` | ad soyad, e-posta (tekil, küçük harf), BCrypt şifre özeti, rol (`USER`, `ORGANIZER`, `ADMIN`), kilit |
| Katalog | `categories` | `Category` | ad (tekil), görsel |
| | `artists` | `Artist` | ad (tekil), biyografi |
| | `venues` | `Venue` | ad, şehir, sıra sayısı (1-26), sıradaki koltuk (1-40) |
| | `events` | `Event` | ad, açıklama, kategori, sanatçı, mekan, organizatör, başlangıç zamanı, fiyat (0-100000 TL), görsel |
| Bilet ve ödeme | `tickets` | `Ticket` | etkinlik, sahip, koltuk, durum (`HELD`, `PAID`, `CANCELLED`), ayırma bitişi, tekil bilet kodu, tekil `seat_lock`, sipariş, ödenen tutar |
| | `orders` | `TicketOrder` | müşteri, etkinlik, biletler, ara toplam, indirim yüzdesi, indirim, toplam, kupon |
| | `payments` | `Payment` | sipariş (bire bir), tekil `PAY-` referansı, tutar, yöntem (`CARD`, `FREE`), durum (`COMPLETED`, `PARTIALLY_REFUNDED`, `REFUNDED`), iade tutarı |
| | `coupons` | `Coupon` | kod (tekil, büyük harf), indirim yüzdesi (1-90), kullanım hakkı (1-1000), kullanım sayısı, son geçerlilik günü, açık/kapalı |
| Takip | `artist_follows` | `ArtistFollow` | takipçi + sanatçı tekil |
| | `category_follows` | `CategoryFollow` | takipçi + kategori tekil |
| | `favorites` | `Favorite` | sahip + etkinlik tekil |
| | `notifications` | `Notification` | alıcı, etkinlik, mesaj, okundu, zaman |
| Değerlendirme | `reviews` | `Review` | yazar + etkinlik tekil, puan (1-5), yorum (en fazla 500 karakter) |
| Destek | `contact_messages` | `ContactMessage` | ad, e-posta, konu, mesaj (en az 10 karakter), okundu |
| Yönetim | `audit_logs` | `AuditLog` | işlemi yapan admin, işlem türü (`AuditAction`), ayrıntı (en fazla 300 karakter), zaman |

## İlişkiler

```mermaid
erDiagram
    USERS ||--o{ EVENTS : "organizatör"
    CATEGORIES ||--o{ EVENTS : "kategori"
    ARTISTS ||--o{ EVENTS : "sanatçı"
    VENUES ||--o{ EVENTS : "mekan"
    USERS ||--o{ TICKETS : "sahibi"
    EVENTS ||--o{ TICKETS : "koltuk"
    USERS ||--o{ ORDERS : "müşteri"
    EVENTS ||--o{ ORDERS : "etkinlik"
    ORDERS ||--|{ TICKETS : "içerir"
    ORDERS ||--|| PAYMENTS : "ödeme"
    COUPONS |o--o{ ORDERS : "indirim"
    USERS ||--o{ REVIEWS : "yazar"
    EVENTS ||--o{ REVIEWS : "puan"
    USERS ||--o{ ARTIST_FOLLOWS : "takipçi"
    ARTISTS ||--o{ ARTIST_FOLLOWS : "takip"
    USERS ||--o{ CATEGORY_FOLLOWS : "takipçi"
    CATEGORIES ||--o{ CATEGORY_FOLLOWS : "takip"
    USERS ||--o{ FAVORITES : "sahibi"
    EVENTS ||--o{ FAVORITES : "favori"
    USERS ||--o{ NOTIFICATIONS : "alıcı"
    EVENTS ||--o{ NOTIFICATIONS : "etkinlik"
    USERS ||--o{ AUDIT_LOGS : "admin"
```

`contact_messages` tablosu diğer tablolara bağlı değildir.

## Kurallar

- Aynı koltuk aynı etkinlikte iki aktif bilete dönüşemez: servis dolu koltuğu reddeder, `seat_lock` tekil sütunu da ikinci kaydı engeller. Bilet iptal edilince kilit boşalır.
- Kullanıcı veya etkinlik silinince bağlı takip, favori, bildirim, yorum ve işlem kaydı satırları veritabanında zincirleme silinir (`@OnDelete`). Bileti satılmış etkinlik ise silinemez (iş kuralı).
- Para tutarları tam sayı TL'dir. Kupon indirimi her bilette ayrı hesaplanıp aşağı yuvarlanır, siparişte ara toplam, indirim ve toplam ayrı saklanır.
- Enum alanlar metin olarak saklanır (`EnumType.STRING`).
- Sayfanın ihtiyaç duyduğu ilişkiler `@EntityGraph` ile tek sorguda yüklenir; `EAGER` ilişki kullanılmaz.

## Test verisi

- Entegrasyon ve E2E testleri H2 üzerinde çalışır, her test kendi verisini kurar ve `@AfterEach` / `@BeforeEach` içinde temizler.
- AI ajanı kendi test verisini kurar ve her senaryodan önce H2'nin anlık görüntüsünü geri yükler.

## İlgili prompt

[prompts/02-database-implementation.md](prompts/02-database-implementation.md)
