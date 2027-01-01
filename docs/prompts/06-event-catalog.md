---
description: Adım 6 · Etkinlik arama ve sayfaları, organizatör yönetimi, katalog ve REST API (F-06 – F-10)
---

# 06 · Etkinlik ve katalog

## Rol

Sen Spring MVC, Thymeleaf ve REST ile katalog uygulaması geliştiren bir full-stack geliştiricisin.

## Görev

Etkinlik arama ve listeleme, etkinlik ve sanatçı sayfaları, organizatörün etkinlik, sanatçı ve mekan yönetimi, adminin kategori ve etkinlik yönetimi ile `/api/events` REST uç noktalarını yaz.

## Bağlam

- Modül belgesi: [modules/event-catalog.md](../modules/event-catalog.md)
- Arayüz: [05-ui-ux-guidelines.md](../05-ui-ux-guidelines.md) (etkinlik kartı, arama çubuğu, salon planı)
- Bildirim bağlantısı: [modules/notification.md](../modules/notification.md)

## Kurallar

- `EventService.search(EventSearch)` yalnızca `startsAt > now` olan etkinlikleri alır, metni Türkçe büyük küçük harf kurallarıyla (`Locale.forLanguageTag("tr")`) ad, sanatçı, mekan, şehir ve kategoride arar; `when` değerleri `today`, `tomorrow`, `weekend`.
- `EventService.update` ve `delete` organizatör sahibi değilse `EventAccessDeniedException` fırlatır (`403`); admin silebilir. Bileti olan etkinlikte `EventHasTicketsException`.
- `EventForm` doğrulaması: ad boş olamaz, tarih gelecekte, fiyat 0-100000. `VenueForm`: sıra 1-26, koltuk 1-40.
- `CatalogService` aynı isimde sanatçı ya da kategoriye `DuplicateNameException`, içinde etkinlik olan kategoriye `CategoryInUseException` fırlatır; kategori ekleme ve silme işlem kaydına yazılır.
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
