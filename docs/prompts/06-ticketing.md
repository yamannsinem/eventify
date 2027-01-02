---
description: Adım 6 · Koltuk seçimi, 10 dakikalık ayırma, ödeme, iptal ve satış raporu (F-11 – F-15)
---

# 06 · Bilet ve satış

## Rol

Sen eşzamanlı rezervasyon kuralları olan bir bilet sistemi geliştiren bir backend geliştiricisisin.

## Görev

Müşterinin salon planından koltuk seçip 10 dakika ayırmasını, demo ödemeyle bileti almasını, ayırmayı bırakmasını ve biletini iptal etmesini; organizatör ve adminin satış raporunu görmesini sağlayan `TicketService`, `TicketController`, `SalesController` ve sayfaları yaz.

## Bağlam

- Modül belgesi: [modules/ticketing.md](../modules/ticketing.md)
- Salon planı ve ödeme ekranı: [05-ui-ux-guidelines.md](../05-ui-ux-guidelines.md)

## Kurallar

- Sınırlar adlandırılmış sabit ya da metottur: `TicketService.MAX_SEATS = 4`, `TicketService.HOLD_MINUTES = 10`, iptal sınırı `Ticket.canBeCancelledAt(now)` içinde 24 saat.
- `holdSeats(eventId, seats, email)`: koltuk sayısı 1-4, koltuk salonda var, etkinlik başlamamış, koltuk başkası tarafından `HELD` (süresi dolmamış) ya da `PAID` değil. Müşterinin aynı etkinlikteki önceki ayırması önce bırakılır. Hatalarda `TicketException` mesajı koltuk adını içerir.
- Ayırma `heldUntil = now + 10 dakika` ile `HELD` durumunda kaydedilir; süresi dolmuş ayırmalar koltuğu tutmaz.
- Biletin fiyatı oluşurken `event.priceForSeat(koltuk)` ile koltuğun fiyat kategorisinden yazılır; ödeme sayfasındaki toplam bilet fiyatlarının toplamıdır. Salon planında her koltuk `data-price` taşır, seçilen koltukların toplamı sayfada anlık hesaplanır; kategorili etkinlikte koltuklar `zone-1`, `zone-2`, `zone-3` renkleriyle çizilir ve `zone-legend` kategorilerin sıralarını ve fiyatlarını gösterir.
- `seat_lock` tekil sütunu yarış durumunda ikinci kaydı engeller; `DataIntegrityViolationException` kullanıcıya "Seçtiğin koltuk az önce başkası tarafından alındı" mesajlı `TicketException` olarak döner.
- `pay(eventId, email)`: müşterinin süresi dolmamış ayırması yoksa `TicketException`; varsa biletler `PAID` olur ve her biri tekil `EVT-` kodu alır.
- `cancel(ticketId, email)`: bilet başkasınınsa `AccessDeniedException` (`403`), etkinliğe 24 saat ya da daha az kaldıysa `TicketException`; iptal koltuğun kilidini boşaltır.
- `salesReport(email, admin)` her etkinlik için bir `SalesRow` üretir: satılan bilet, kapasite, doluluk, gelir. Organizatör yalnızca kendi etkinliklerini, admin hepsini görür; sayfa toplam satılan bilet ve toplam geliri de gösterir (`totalSold`, `totalRevenue`).
- Controller kural ihlalinde `302 /events/{id}#koltuklar`, başarıda `302 /checkout/{id}` döner. Ödeme sayfası ayırma yoksa `302 /events/{id}`.

## Kaçınılacaklar

- Saati `LocalDateTime.now()` ile almak; her zaman enjekte edilen `Clock`.
- Organizatör ya da admin için bilet kaydı oluşturmak.

## Çıktı

`TicketService`, `TicketController`, `SalesController`, `SalesRow`, `TicketException`, `tickets/checkout.html`, `tickets/list.html`, `organizer/sales.html`, `events/detail.html` içindeki salon planı.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer; sınır değerler (0, 1, 4, 5 koltuk; 23, 24, 25 saat) parametreli testlerle doğrulanır.
- [ ] Aynı koltuk iki müşteriye satılamaz (entegrasyon testi).
- [ ] Süresi dolan ayırma koltuğu başka müşteriye açar.
- [ ] İki bilet satılmış etkinlikte satış raporu 2 bilet ve doğru geliri gösterir.
