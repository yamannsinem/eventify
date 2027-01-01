# Modül · Bilet ve satış

## Amaç

Müşterinin salon planından koltuk seçmesi, koltukların 10 dakika ayrılması, demo ödemeyle biletin oluşması, etkinliğe 24 saatten fazla varken iptal edilmesi ve organizatörle adminin satış raporunu görmesi.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-11 | Koltuk seçimi | Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. |
| F-12 | Geçici ayırma | Seçilen koltuklar 10 dakika müşteriye ayrılır. Süre dolunca koltuk başka müşteriye açılır. Aynı koltuk iki kişiye satılamaz. Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır, yani kendi ayırdığı koltuğu tekrar seçebilir. Başka müşterinin ayırdığı koltuk seçilemez. |
| F-13 | Ödeme | Demo ödeme ile ayrılan koltuklar bilete dönüşür, her biletin tekil kodu olur. Ayırma süresi dolmuşsa ödeme yapılamaz. |
| F-14 | Biletlerim ve iptal | Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır. |
| F-15 | Satış raporu | Organizatör kendi etkinliklerinin satılan bilet, doluluk ve gelirini görür. Admin tüm etkinliklerinkini görür. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Yalnızca müşteri bilet alır; organizatör ve admin `403` alır.
- Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk ya da başlamış etkinlik için ayırma yapılmaz.
- Seçilen koltuklar 10 dakika müşteriye ayrılır (`HELD`). Süre dolunca koltuk başkasına açılır.
- Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır; başka müşterinin ayırdığı koltuk seçilemez.
- Aynı koltuk iki kişiye satılamaz; `seat_lock` tekil sütunu bunu veritabanında da engeller.
- Demo ödemeyle biletler `PAID` olur ve her biri tekil `EVT-` kodu alır. Ayırma süresi dolmuşsa ödeme yapılamaz. Kart bilgisi istenmez.
- Müşteri yalnızca kendi biletini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilir, koltuk yeniden satışa açılır.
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
| Form ve veri nesnesi | `SalesRow` |
| İstisna | `TicketException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (6)

- [`TicketServiceTest.holdSeats_seatCountLimits`](../../.github/prompts/TicketServiceTest/holdSeats_seatCountLimits.prompt.md) · F-11 · Koltuk sayısı sınır değerleri: en az 1, en fazla 4 koltuk
- [`TicketServiceTest.holdSeats_keepsSeatForTenMinutes`](../../.github/prompts/TicketServiceTest/holdSeats_keepsSeatForTenMinutes.prompt.md) · F-12 · Seçilen koltuk 10 dakika boyunca ödeme bekliyor olarak ayrılır
- [`TicketServiceTest.holdSeats_takenSeat_isRejected`](../../.github/prompts/TicketServiceTest/holdSeats_takenSeat_isRejected.prompt.md) · F-11, F-12 · Başkasının aldığı koltuk seçilemez
- [`TicketServiceTest.pay_withoutActiveHold_isRejected`](../../.github/prompts/TicketServiceTest/pay_withoutActiveHold_isRejected.prompt.md) · F-13 · Ayırma süresi dolmuşsa ödeme yapılamaz
- [`TicketServiceTest.cancel_onlyMoreThan24HoursBefore`](../../.github/prompts/TicketServiceTest/cancel_onlyMoreThan24HoursBefore.prompt.md) · F-14 · Bilet etkinliğe 24 saatten fazla varken iptal edilebilir
- [`TicketServiceTest.salesReport_organizerSeesOnlyOwnEvents`](../../.github/prompts/TicketServiceTest/salesReport_organizerSeesOnlyOwnEvents.prompt.md) · F-15 · Satış raporu organizatöre yalnızca kendi etkinliklerinin satılan bilet, doluluk ve gelirini gösterir

**Entegrasyon** (6)

- [`TicketFlowIT.customer_holdsAndPaysSeats`](../../.github/prompts/TicketFlowIT/customer_holdsAndPaysSeats.prompt.md) · F-11, F-13 · Müşteri iki koltuk ayırır, öder ve biletleri Biletlerim sayfasında görür
- [`TicketFlowIT.sameSeat_cannotBeTakenTwice`](../../.github/prompts/TicketFlowIT/sameSeat_cannotBeTakenTwice.prompt.md) · F-12 · Aynı koltuk iki farklı müşteriye satılamaz
- [`TicketFlowIT.expiredHold_releasesSeat`](../../.github/prompts/TicketFlowIT/expiredHold_releasesSeat.prompt.md) · F-12 · Süresi dolan ayırma koltuğu serbest bırakır, başka müşteri alabilir
- [`TicketFlowIT.organizer_cannotHoldSeats`](../../.github/prompts/TicketFlowIT/organizer_cannotHoldSeats.prompt.md) · F-11, G-02 · Organizatör bilet alamaz (403)
- [`TicketFlowIT.salesReport_showsSoldTicketsAndRevenue`](../../.github/prompts/TicketFlowIT/salesReport_showsSoldTicketsAndRevenue.prompt.md) · F-15 · Satış raporu satılan bilet sayısını ve geliri gösterir
- [`TicketFlowIT.cancel_ownTicketOnly`](../../.github/prompts/TicketFlowIT/cancel_ownTicketOnly.prompt.md) · F-14, G-04 · Müşteri kendi biletini iptal eder, başka müşteri aynı bileti iptal edemez

**Uçtan uca** (4)

- [`AdminManagementJourneyE2E.admin_managesCategoriesEventsAndSales`](../../.github/prompts/AdminManagementJourneyE2E/admin_managesCategoriesEventsAndSales.prompt.md) · F-09, F-08, F-15 · Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür
- [`OrganizerJourneyE2E.organizer_managesCatalogEditsEvent_andSeesSales`](../../.github/prompts/OrganizerJourneyE2E/organizer_managesCatalogEditsEvent_andSeesSales.prompt.md) · F-09, F-08, F-15 · Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür
- [`TicketJourneyE2E.customer_buysTwoSeats`](../../.github/prompts/TicketJourneyE2E/customer_buysTwoSeats.prompt.md) · F-11, F-13 · Ziyaretçi giriş yapar, iki koltuk seçer, öder ve biletlerini görür
- [`TicketJourneyE2E.customer_cancelsTicket`](../../.github/prompts/TicketJourneyE2E/customer_cancelsTicket.prompt.md) · F-14 · Müşteri biletini iptal eder, bilet İptal edildi olarak görünür

## İlgili prompt

[prompts/06-ticketing.md](../prompts/06-ticketing.md)
