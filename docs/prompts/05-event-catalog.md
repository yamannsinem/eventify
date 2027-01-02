---
description: Adım 5 · Etkinlik arama ve sayfaları, organizatör yönetimi, katalog ve REST API (F-06 – F-10)
---

# 05 · Etkinlik ve katalog

## Rol

Sen Spring MVC, Thymeleaf ve REST ile katalog uygulaması geliştiren bir full-stack geliştiricisin.

## Görev

Etkinlik arama ve listeleme, etkinlik ve sanatçı sayfaları, organizatörün etkinlik, sanatçı ve mekan yönetimi, adminin kategori ve etkinlik yönetimi ile `/api/events` REST uç noktalarını yaz.

## Bağlam

- Modül belgesi: [modules/event-catalog.md](../modules/event-catalog.md)
- Arayüz: [05-ui-ux-guidelines.md](../05-ui-ux-guidelines.md) (etkinlik kartı, arama çubuğu, salon planı)
- Bildirim bağlantısı: [modules/notification.md](../modules/notification.md)

## Kurallar

- `EventService.search(EventSearch)` yalnızca `startsAt > now` olan etkinlikleri alır, metni Türkçe büyük küçük harf kurallarıyla (`Locale.forLanguageTag("tr")`) ad, sanatçı, mekan, şehir ve kategoride arar; `when` değerleri `today`, `tomorrow`, `weekend`, `week`, `month`, `nextmonth`, `range`. `from` ve `to` (ISO tarih) aralığı iki ucu dahil uygular, ters girilirse yer değiştirir. Tarih aralığı alanları `data-range-for` ile seçime bağlıdır, yalnızca `range` seçilince görünür ve gönderilir.
- `EventService.cityCounts()` yaklaşan etkinliği olan şehirleri `CityCount(ad, sayı)` olarak, sayıya göre azalan ve eşitlikte Türkçe alfabeye göre sıralı döner; ana sayfa ve etkinlikler sayfası şehir seçeneklerini buradan üretir.
- `EventService.update` ve `delete` organizatör sahibi değilse `EventAccessDeniedException` fırlatır (`403`); admin silebilir. Bileti olan etkinlikte `EventHasTicketsException`.
- `EventForm` doğrulaması: ad boş olamaz, tarih gelecekte, fiyat 0-100000. `frontPrice` ve `middlePrice` isteğe bağlı, 0-100000. `VenueForm`: sıra 1-26, koltuk 1-40; şehir `Provinces.ALL` listesinden seçilir, listede olmayan şehir "Listeden bir il seçin" hatası verir.
- `Event.zoneOf(koltuk)` sırayı üçe böler (`satır * 3 / sıra sayısı`), `priceForSeat` kategorinin fiyatını, boşsa standart fiyatı döner; `getPriceZones()` salon planı açıklaması için `PriceZone(no, sıralar, fiyat)` listesi verir. Kartlarda `minPrice` gösterilir.
- `CatalogService` aynı isimde sanatçı ya da kategoriye `DuplicateNameException`, içinde etkinlik olan kategoriye `CategoryInUseException` fırlatır.
- Etkinlik oluşturulunca `NotificationService.notifyFollowers(event)` çağrılır ve flash mesajı kaç takipçiye bildirim gittiğini söyler.
- `EventApiController` `EventResponse` kayıtlarını JSON döner, olmayan id'de `404`.
- Olmayan etkinlik ve sanatçı sayfası `NotFoundException` ile `404` döner.

## Kaçınılacaklar

- Geçmiş etkinlikleri arama sonucunda ya da API'de göstermek.
- `String.toLowerCase()`'i yerel ayarsız kullanmak (İ/ı sorunları).

## Çıktı

`event` paketindeki servisler, controller'lar, formlar ve istisnalar; `index.html`, `events/*.html`, `organizer/events.html`, `organizer/event-form.html`, `organizer/artists.html`, `organizer/venues.html`, `admin/categories.html`, `admin/events.html`, `fragments/event.html`.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer.
- [ ] Başka organizatörün etkinliğini düzenleme ve silme isteği `403` döner, veri değişmez.
- [ ] `GET /api/events?city=Ankara` yalnızca o şehirdeki yaklaşan etkinlikleri döner.
