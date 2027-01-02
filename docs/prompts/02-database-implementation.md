---
description: Adım 2 · 14 tablonun JPA varlıkları, ilişkileri, kısıtları ve depoları
---

# 02 · Veritabanı uygulaması

## Rol

Sen Spring Data JPA ve Hibernate ile ilişkisel veri modeli kuran bir backend geliştiricisisin.

## Görev

[04-database-design.md](../04-database-design.md) belgesindeki 14 tabloyu JPA varlıkları ve `JpaRepository` arayüzleri olarak yaz.

## Bağlam

- [04-database-design.md](../04-database-design.md): tablolar, alanlar, ilişkiler, ER diyagramı
- [02-functional-requirements.md](../02-functional-requirements.md): sınır değerler (sıra 1-26, koltuk 1-40, fiyat 0-100000, mesaj en az 10 karakter)
- Varlıklar ait oldukları modül paketinde durur: `user.User`, `event.Event`, `ticket.Ticket`, `follow.Notification`, `contact.ContactMessage`

## Kurallar

- Tablo adları çoğul ve küçük harflidir (`@Table(name = "tickets")`); enum alanlar `@Enumerated(EnumType.STRING)`.
- Tekillik hem `@UniqueConstraint` ya da `unique = true` hem servis kontrolüyle sağlanır: e-posta, kategori adı, sanatçı adı, bilet kodu, takip, favori ve bekleme listesi çiftleri, kullanıcı başına tek profil fotoğrafı, `seat_lock`.
- Takip, favori, bildirim, bekleme listesi, profil fotoğrafı ve organizatör başvurusu tablolarında kullanıcıya ve etkinliğe bağlı yabancı anahtarlar `@OnDelete(action = OnDeleteAction.CASCADE)` taşır.
- Profil fotoğrafı `user_avatars` tablosunda `bytea` sütununda tutulur (`columnDefinition = "bytea"`); H2 testleri de PostgreSQL kipinde aynı türü kullanır.
- Varlık, kendi durumunu değiştiren küçük metotları taşır: `Ticket.markPaid`, `Ticket.cancel`, `Ticket.canBeCancelledAt`, `Notification.markRead`.
- Varlıkların yapıcıları zorunlu alanları alır; JPA için korumalı boş yapıcı bulunur.
- Repository metot adları Spring Data sorgu türetme kuralına uyar (`findByEventIdAndStatusIn`, `existsByEmailIgnoreCase`).

## Kaçınılacaklar

- Elle yazılmış DDL ya da migration.
- Gereksiz çift yönlü ilişkiler.
- Para tutarında `double`; tutarlar tam sayı TL'dir.

## Çıktı

14 `@Entity` sınıfı, enum'lar (`Role`, `TicketStatus`, `ApplicationStatus`) ve 14 `JpaRepository` arayüzü.

## Kabul kriterleri

- [ ] Boş PostgreSQL veritabanında uygulama açılınca 14 tablo oluşur.
- [ ] H2 test profilinde entegrasyon testlerinin `deleteAll` temizliği yabancı anahtar hatası vermez.
- [ ] Aynı koltuğa ikinci aktif bilet veritabanı kısıtı nedeniyle kaydedilemez.
