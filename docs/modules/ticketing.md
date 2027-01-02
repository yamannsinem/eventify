# Modül · Bilet ve satış

## Amaç

Müşterinin salon planından koltuk seçmesi, koltukların 10 dakika ayrılması, demo ödemeyle biletin oluşması, etkinliğe 24 saatten fazla varken iptal edilmesi ve organizatörle adminin satış raporunu görmesi.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-11 | Koltuk seçimi | Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. Salon sıralara göre üç fiyat kategorisine ayrılır: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalanı 3. kategori (standart fiyat). Her koltuğun fiyatı kategorisinden gelir, fiyatı girilmemiş kategori standart fiyatı kullanır; ödeme tutarı seçilen koltukların fiyatları toplamıdır. |
| F-12 | Geçici ayırma | Seçilen koltuklar 10 dakika müşteriye ayrılır. Süre dolunca koltuk başka müşteriye açılır. Aynı koltuk iki kişiye satılamaz. Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır, yani kendi ayırdığı koltuğu tekrar seçebilir. Başka müşterinin ayırdığı koltuk seçilemez. |
| F-13 | Ödeme | Demo ödeme ile ayrılan koltuklar bilete dönüşür, her biletin tekil kodu olur. Ayırma süresi dolmuşsa ödeme yapılamaz. |
| F-14 | Biletlerim ve iptal | Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır. |
| F-15 | Satış raporu | Organizatör kendi etkinliklerinin satılan bilet, doluluk ve gelirini görür. Admin tüm etkinliklerinkini görür. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Yalnızca müşteri bilet alır; organizatör ve admin `403` alır.
- Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk ya da başlamış etkinlik için ayırma yapılmaz.
- Salon sıralara göre üçe bölünür: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalanı standart fiyat. Biletin fiyatı koltuk ayrılırken koltuğun kategorisinden yazılır, ödeme tutarı koltuk fiyatlarının toplamıdır. Salon planında koltuklar kategorisine göre renklenir.
- Seçilen koltuklar 10 dakika müşteriye ayrılır (`HELD`). Süre dolunca koltuk başkasına açılır.
- Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır; başka müşterinin ayırdığı koltuk seçilemez.
- Aynı koltuk iki kişiye satılamaz; `seat_lock` tekil sütunu bunu veritabanında da engeller.
- Demo ödemeyle biletler `PAID` olur ve her biri tekil `EVT-` kodu alır. Ayırma süresi dolmuşsa ödeme yapılamaz. Kart bilgisi istenmez.
- Müşteri yalnızca kendi biletini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilir, koltuk yeniden satışa açılır ve `SeatReleasedEvent` ile bekleme listesine haber verilir (bkz. [notification](notification.md)).
- Satış raporu her etkinlik için satılan bilet, kapasite, doluluk ve geliri gösterir; toplam satılan bilet ve toplam gelir ayrıca verilir. Organizatör yalnızca kendi etkinliklerini (`/organizer/sales`), admin bütün etkinlikleri (`/admin/sales`) görür.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `POST /events/{id}/hold` (`seats`, örneğin `A1`; birden fazla olabilir) | Müşteri | Başarılı: `302 /checkout/{id}`. Kural ihlali: `302 /events/{id}#koltuklar`. Diğer roller: `403` |
| `GET /checkout/{id}` | Müşteri | Ayrılmış koltuk varsa `200`, yoksa `302 /events/{id}` |
| `POST /checkout/{id}/pay` | Müşteri | Başarılı: `302 /tickets`. Ayırma yoksa: `302 /events/{id}` |
| `POST /checkout/{id}/release` | Müşteri | `302 /events/{id}` |
| `GET /tickets` | Müşteri | `200`. Diğer roller: `403` |
| `POST /tickets/{ticketId}/cancel` | Müşteri | Kendi bileti: `302 /tickets`. Başkasının bileti: `403` |
| `GET /organizer`, `/organizer/events`, `/organizer/events/new`, `/organizer/artists`, `/organizer/venues`, `/organizer/sales` | Organizatör | `200`. Admin ve müşteri: `403` |

## Sayfalar

`templates/events/detail.html`, `templates/tickets/checkout.html`, `templates/tickets/list.html`, `templates/organizer/sales.html`

## Sınıflar

Paket: `com.eventify.ticket`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `Ticket`, `TicketStatus` |
| Repository | `TicketRepository` |
| Servis | `TicketService` |
| Controller | `SalesController`, `TicketController` |
| Form ve veri nesnesi | `SalesRow`, `SeatReleasedEvent` |
| İstisna | `TicketException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (14)

- [`EventServiceTest.priceZones_splitRowsIntoThreeCategories`](../../.github/prompts/EventServiceTest/priceZones_splitRowsIntoThreeCategories.prompt.md) · F-11 · Salon ön, orta ve arka olarak üç fiyat kategorisine ayrılır, boş kategori standart fiyatı kullanır
- [`FormValidationTest.eventForm_priceBoundaries`](../../.github/prompts/FormValidationTest/eventForm_priceBoundaries.prompt.md) · F-08, F-11 · Etkinlik formu: standart, 1. ve 2. kategori fiyatı 0 ile 100000 TL arasında olmalı
- [`TicketServiceTest.holdSeats_seatCountLimits`](../../.github/prompts/TicketServiceTest/holdSeats_seatCountLimits.prompt.md) · F-11 · Koltuk sayısı sınır değerleri: en az 1, en fazla 4 koltuk
- [`TicketServiceTest.holdSeats_keepsSeatForTenMinutes`](../../.github/prompts/TicketServiceTest/holdSeats_keepsSeatForTenMinutes.prompt.md) · F-12 · Seçilen koltuk 10 dakika boyunca ödeme bekliyor olarak ayrılır
- [`TicketServiceTest.holdSeats_pricesEachSeatByItsRowCategory`](../../.github/prompts/TicketServiceTest/holdSeats_pricesEachSeatByItsRowCategory.prompt.md) · F-11, F-13 · Her koltuk bulunduğu sıranın fiyat kategorisinden fiyatlanır
- [`TicketServiceTest.holdSeats_takenSeat_isRejected`](../../.github/prompts/TicketServiceTest/holdSeats_takenSeat_isRejected.prompt.md) · F-11, F-12 · Başkasının aldığı koltuk seçilemez
- [`TicketServiceTest.pay_withoutActiveHold_isRejected`](../../.github/prompts/TicketServiceTest/pay_withoutActiveHold_isRejected.prompt.md) · F-13 · Ayırma süresi dolmuşsa ödeme yapılamaz
- [`TicketServiceTest.cancel_onlyMoreThan24HoursBefore`](../../.github/prompts/TicketServiceTest/cancel_onlyMoreThan24HoursBefore.prompt.md) · F-14 · Bilet etkinliğe 24 saatten fazla varken iptal edilebilir
- [`TicketServiceTest.cancel_releasesSeatForWaitlist`](../../.github/prompts/TicketServiceTest/cancel_releasesSeatForWaitlist.prompt.md) · F-14, F-23, G-04 · İptal edilen bilet koltuğu bekleme listesine açar, iptal edilemeyen bilette haber gitmez; başkasının bileti iptal edilemez
- [`TicketServiceTest.salesReport_organizerSeesOnlyOwnEvents`](../../.github/prompts/TicketServiceTest/salesReport_organizerSeesOnlyOwnEvents.prompt.md) · F-15 · Satış raporu organizatöre yalnızca kendi etkinliklerinin satılan bilet, doluluk ve gelirini gösterir
- [`TicketServiceTest.holdSeats_seatOutsideVenue_isRejected`](../../.github/prompts/TicketServiceTest/holdSeats_seatOutsideVenue_isRejected.prompt.md) · F-11 · Salonda olmayan ya da biçimi bozuk koltuk numarası reddedilir (salon 5 sıra x 10 koltuk)
- [`TicketServiceTest.holdSeats_startedEventOrNoSeats_isRejected`](../../.github/prompts/TicketServiceTest/holdSeats_startedEventOrNoSeats_isRejected.prompt.md) · F-11 · Başlamış etkinlikte ve koltuk listesi gönderilmeden koltuk ayrılmaz
- [`TicketServiceTest.holdSeats_sameSeatSavedAtSameMoment_asksToRetry`](../../.github/prompts/TicketServiceTest/holdSeats_sameSeatSavedAtSameMoment_asksToRetry.prompt.md) · F-12 · Aynı koltuk aynı anda başkasına kaydedilirse müşteriden tekrar denemesi istenir
- [`TicketServiceTest.releaseHolds_deletesOnlyOwnHeldSeats`](../../.github/prompts/TicketServiceTest/releaseHolds_deletesOnlyOwnHeldSeats.prompt.md) · F-12 · Koltuk seçimi iptal edilince yalnızca müşterinin o etkinlikteki ayırmaları silinir

**Entegrasyon** (11)

- [`FollowFlowIT.soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled`](../../.github/prompts/FollowFlowIT/soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled.prompt.md) · F-23, F-14 · Tükenen etkinlikte müşteri bekleme listesine girer, bilet iptal edilince bildirim alır ve listeden düşer
- [`TicketFlowIT.customer_holdsAndPaysSeats`](../../.github/prompts/TicketFlowIT/customer_holdsAndPaysSeats.prompt.md) · F-11, F-13 · Müşteri iki koltuk ayırır, öder ve biletleri Biletlerim sayfasında görür
- [`TicketFlowIT.zonePrices_areChargedPerSeat`](../../.github/prompts/TicketFlowIT/zonePrices_areChargedPerSeat.prompt.md) · F-11, F-13 · Fiyat kategorili etkinlikte ödeme tutarı koltukların sıra fiyatlarının toplamıdır
- [`TicketFlowIT.sameSeat_cannotBeTakenTwice`](../../.github/prompts/TicketFlowIT/sameSeat_cannotBeTakenTwice.prompt.md) · F-12 · Aynı koltuk iki farklı müşteriye satılamaz
- [`TicketFlowIT.expiredHold_releasesSeat`](../../.github/prompts/TicketFlowIT/expiredHold_releasesSeat.prompt.md) · F-12 · Süresi dolan ayırma koltuğu serbest bırakır, başka müşteri alabilir
- [`TicketFlowIT.organizer_cannotHoldSeats`](../../.github/prompts/TicketFlowIT/organizer_cannotHoldSeats.prompt.md) · F-11, G-02 · Organizatör bilet alamaz (403)
- [`TicketFlowIT.salesReport_showsSoldTicketsAndRevenue`](../../.github/prompts/TicketFlowIT/salesReport_showsSoldTicketsAndRevenue.prompt.md) · F-15 · Satış raporu satılan bilet sayısını ve geliri gösterir
- [`TicketFlowIT.cancel_ownTicketOnly`](../../.github/prompts/TicketFlowIT/cancel_ownTicketOnly.prompt.md) · F-14, G-04 · Müşteri kendi biletini iptal eder, başka müşteri aynı bileti iptal edemez
- [`TicketFlowIT.checkoutWithoutHold_returnsToEvent_andReleaseDropsHold`](../../.github/prompts/TicketFlowIT/checkoutWithoutHold_returnsToEvent_andReleaseDropsHold.prompt.md) · F-12, F-13 · Ayrılmış koltuk yokken ödeme sayfası ve ödeme etkinliğe geri döner, koltuk seçimi iptal edilince ayırma kalkar
- [`TicketFlowIT.seatOutsideVenue_isRejected`](../../.github/prompts/TicketFlowIT/seatOutsideVenue_isRejected.prompt.md) · F-11 · Salonda olmayan koltuk seçilemez, müşteri etkinlik sayfasına hata mesajıyla döner
- [`TicketFlowIT.sameSeat_tenCustomersAtOnce_onlyOneGetsIt`](../../.github/prompts/TicketFlowIT/sameSeat_tenCustomersAtOnce_onlyOneGetsIt.prompt.md) · F-12 · Aynı koltuğa aynı anda basan 10 müşteriden yalnızca biri koltuğu alır, diğerleri hata mesajı görür

**Uçtan uca** (4)

- [`AdminManagementJourneyE2E.admin_managesCategoriesEventsAndSales`](../../.github/prompts/AdminManagementJourneyE2E/admin_managesCategoriesEventsAndSales.prompt.md) · F-09, F-08, F-15 · Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür
- [`OrganizerJourneyE2E.organizer_managesCatalogEditsEvent_andSeesSales`](../../.github/prompts/OrganizerJourneyE2E/organizer_managesCatalogEditsEvent_andSeesSales.prompt.md) · F-09, F-08, F-15 · Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür
- [`TicketJourneyE2E.customer_buysTwoSeats`](../../.github/prompts/TicketJourneyE2E/customer_buysTwoSeats.prompt.md) · F-11, F-13 · Ziyaretçi giriş yapar, iki koltuk seçer, öder ve biletlerini görür
- [`TicketJourneyE2E.customer_cancelsTicket`](../../.github/prompts/TicketJourneyE2E/customer_cancelsTicket.prompt.md) · F-14 · Müşteri biletini iptal eder, bilet İptal edildi olarak görünür

## İlgili prompt

[prompts/06-ticketing.md](../prompts/06-ticketing.md)
