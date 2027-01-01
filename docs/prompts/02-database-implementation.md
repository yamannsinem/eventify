---
description: Adım 2 · 16 tablonun JPA varlıkları, ilişkileri, kısıtları ve depoları
---

# 02 · Veritabanı uygulaması

## Rol

Sen Spring Data JPA ve Hibernate ile ilişkisel veri modeli kuran bir backend geliştiricisisin.

## Görev

[04-database-design.md](../04-database-design.md) belgesindeki 16 tabloyu JPA varlıkları ve `JpaRepository` arayüzleri olarak yaz.

## Bağlam

- [04-database-design.md](../04-database-design.md): tablolar, alanlar, ilişkiler, ER diyagramı
- [02-functional-requirements.md](../02-functional-requirements.md): sınır değerler (sıra 1-26, koltuk 1-40, fiyat 0-100000, indirim %1-90, puan 1-5, yorum 500, ayrıntı 300)
- Varlıklar ait oldukları modül paketinde durur: `user.User`, `event.Event`, `ticket.Ticket`, `order.Coupon` …

## Kurallar

- Tablo adları çoğul ve küçük harflidir (`@Table(name = "tickets")`); enum alanlar `@Enumerated(EnumType.STRING)`.
- Tekillik hem `@UniqueConstraint` hem servis kontrolüyle sağlanır: e-posta, kategori adı, sanatçı adı, kupon kodu, bilet kodu, `PAY-` referansı, takip ve favori çiftleri, yorum yazarı + etkinlik, `seat_lock`.
- Kullanıcıya ve etkinliğe bağlı yabancı anahtarlarda `@OnDelete(action = OnDeleteAction.CASCADE)` kullanılır.
- İlişkiler `LAZY` yüklenir; sayfaların ihtiyaç duyduğu ilişkiler repository metodunda `@EntityGraph(type = LOAD)` ile yüklenir.
- Varlık, kendi durumunu değiştiren küçük metotları taşır: `Ticket.markPaid`, `Ticket.cancel`, `Coupon.use`, `Payment.refund`, `Notification.markRead`.
- Varlıkların yapıcıları zorunlu alanları alır; JPA için korumalı boş yapıcı bulunur.
- Repository metot adları Spring Data sorgu türetme kuralına uyar (`findByEventIdAndStatusIn`, `existsByEmailIgnoreCase`).

## Kaçınılacaklar

- Elle yazılmış DDL ya da migration.
- `FetchType.EAGER`, çift yönlü gereksiz ilişkiler.
- Para tutarında `double`; tutarlar tam sayı TL'dir.

## Çıktı

16 `@Entity` sınıfı, enum'lar (`Role`, `TicketStatus`, `PaymentMethod`, `PaymentStatus`, `AuditAction`) ve 16 `JpaRepository` arayüzü.

## Kabul kriterleri

- [ ] Boş PostgreSQL veritabanında uygulama açılınca 16 tablo oluşur.
- [ ] H2 test profilinde entegrasyon testlerinin `deleteAll` temizliği yabancı anahtar hatası vermez.
- [ ] Aynı koltuğa ikinci aktif bilet veritabanı kısıtı nedeniyle kaydedilemez.
