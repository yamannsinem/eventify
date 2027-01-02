---
description: Adım 7 · Sanatçı ve kategori takibi, favoriler, bildirimler, bekleme listesi ve kişisel akış (F-16 – F-20, F-23, G-05)
---

# 07 · Takip ve bildirim

## Rol

Sen kullanıcıya özel akış ve bildirim sistemi geliştiren bir backend geliştiricisisin.

## Görev

Müşterinin sanatçı ve kategori takip etmesini, favori eklemesini, takip ettiği sanatçı ya da kategoride yeni etkinlik açılınca bildirim almasını, tükenen etkinlikte bekleme listesine girip koltuk açılınca haber almasını ve "Senin için" akışını sağlayan `FollowService`, `NotificationService`, `WaitlistService`, controller'lar ve sayfaları yaz.

## Bağlam

- Modül belgesi: [modules/notification.md](../modules/notification.md)
- Etkinlik oluşturma: [05-event-catalog.md](05-event-catalog.md)
- Zil ve menü: [modules/user-management.md](../modules/user-management.md)

## Kurallar

- `followArtist` ve `followCategory` zaten takip varsa yeni kayıt eklemez (idempotent); olmayan sanatçı ya da kategoride `NotFoundException`.
- `toggleFavorite` kayıt varsa siler ve `false`, yoksa ekler ve `true` döner.
- `NotificationService.notifyFollowers(event)` sanatçı ve kategori takipçilerini birleştirir, her müşteriye tek bildirim yazar; mesaj sanatçı takibinden geldiyse "Takip ettiğin {sanatçı} için yeni etkinlik: {ad}", kategoriden geldiyse "Takip ettiğin {kategori} kategorisinde yeni etkinlik: {ad}". Gönderilen bildirim sayısını döner.
- `open(id, email)` bildirim başkasınınsa `AccessDeniedException`, yoksa `NotFoundException`; açılan bildirim okundu olur ve etkinlik id'si döner.
- `feed(email)` hiçbir takip yoksa depoya gitmeden boş liste döner; yalnızca yaklaşan etkinlikleri içerir.
- Controller'lar işlemden sonra `back` parametresine yalnızca `/` ile başlayıp `//` ile başlamıyorsa döner; değilse varsayılan sayfaya.
- Ziyaretçi `GET /artists/{id}/follow` adresinden giriş sayfasına, girişten sonra sanatçı sayfasına gider.
- `WaitlistService.join(eventId, email)` etkinlik başlamışsa ya da boş koltuk varsa `WaitlistException` fırlatır, müşteri zaten listedeyse mevcut kaydı döner (`waitlist_entries` tablosunda müşteri + etkinlik tekildir).
- `TicketService.cancel` bileti iptal edince `SeatReleasedEvent(eventId)` yayınlar. `WaitlistService` bu olayı `@EventListener` ile dinler, listedeki her müşteriye "{ad} etkinliğinde koltuk açıldı, hemen göz at." bildirimi yazar ve listeyi siler. Bilet modülü bekleme listesini doğrudan çağırmaz.
- Etkinlik sayfasında tükenen etkinlikte müşteriye `waitlist-join` ya da `waitlist-status` ve `waitlist-leave` gösterilir; Takip ettiklerim sayfasında "Bekleme listesi" bölümü `waitlist-row-{eventId}` satırlarıyla listelenir.

## Kaçınılacaklar

- Aynı müşteriye aynı etkinlik için iki bildirim yazmak.
- `back` parametresiyle dış adrese yönlendirmek (açık yönlendirme açığı).

## Çıktı

`FollowService`, `NotificationService`, `WaitlistService`, `WaitlistEntry` varlığı ve deposu, `FollowController`, `NotificationController`, `follow/*.html`, etkinlik sayfasındaki bekleme listesi formu, sanatçı sayfasındaki takipçi sayısı ve butonlar, ana sayfadaki "Senin için" şeridi.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer.
- [ ] Sanatçıyı ve kategoriyi birlikte takip eden müşteri tek bildirim alır.
- [ ] `back=https://ornek.com` ile gelen istek site içi varsayılan sayfaya döner.
- [ ] Tükenen etkinlikte bekleyen müşteri, başka müşteri biletini iptal edince zilde bildirim görür (E2E).
