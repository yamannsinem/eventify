---
description: Adım 7 · Koltuk seçimi, 10 dakikalık ayırma, ödeme ve iptal (F-11 – F-14)
---

# 07 · Bilet ve rezervasyon

## Rol

Sen eşzamanlı rezervasyon kuralları olan bir bilet sistemi geliştiren bir backend geliştiricisisin.

## Görev

Müşterinin salon planından koltuk seçip 10 dakika ayırmasını, ödeme sayfasına geçmesini, ayırmayı bırakmasını ve biletini iptal etmesini sağlayan `TicketService`, `TicketController` ve sayfaları yaz.

## Bağlam

- Modül belgesi: [modules/ticketing.md](../modules/ticketing.md)
- Ödeme, sipariş ve iade: [08-order-payment.md](08-order-payment.md)
- Salon planı ve ödeme ekranı: [05-ui-ux-guidelines.md](../05-ui-ux-guidelines.md)

## Kurallar

- Sınırlar adlandırılmış sabit ya da metottur: `TicketService.MAX_SEATS = 4`, `TicketService.HOLD_MINUTES = 10`, iptal sınırı `Ticket.canBeCancelledAt(now)` içinde 24 saat.
- `holdSeats(eventId, seats, email)`: koltuk sayısı 1-4, koltuk salonda var, etkinlik başlamamış, koltuk başkası tarafından `HELD` (süresi dolmamış) ya da `PAID` değil. Müşterinin aynı etkinlikteki önceki ayırması önce bırakılır. Hatalarda `TicketException` mesajı koltuk adını içerir.
- Ayırma `heldUntil = now + 10 dakika` ile `HELD` durumunda kaydedilir; süresi dolmuş ayırmalar koltuğu tutmaz.
- `seat_lock` tekil sütunu yarış durumunda ikinci kaydı engeller; `DataIntegrityViolationException` kullanıcıya "Seçtiğin koltuk az önce başkası tarafından alındı" mesajlı `TicketException` olarak döner.
- `cancel(ticketId, email)`: bilet başkasınınsa `AccessDeniedException` (`403`), etkinliğe 24 saat ya da daha az kaldıysa `TicketException`; iptal koltuğun kilidini boşaltır.
- Controller kural ihlalinde `302 /events/{id}#koltuklar`, başarıda `302 /checkout/{id}` döner. Ödeme sayfası ayırma yoksa `302 /events/{id}`.

## Kaçınılacaklar

- Saati `LocalDateTime.now()` ile almak; her zaman enjekte edilen `Clock`.
- Organizatör ya da admin için bilet kaydı oluşturmak.

## Çıktı

`TicketService`, `TicketController`, `TicketException`, `tickets/checkout.html`, `tickets/list.html`, `events/detail.html` içindeki salon planı.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer; sınır değerler (0, 1, 4, 5 koltuk; 23, 24, 25 saat) parametreli testlerle doğrulanır.
- [ ] Aynı koltuk iki müşteriye satılamaz (entegrasyon testi).
- [ ] Süresi dolan ayırma koltuğu başka müşteriye açar.
