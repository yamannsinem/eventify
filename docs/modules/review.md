# Modül · Değerlendirme

## Amaç

Etkinliğe katılan müşterinin etkinlik bittikten sonra puan ve yorum bırakması, etkinlik sayfasında ortalama puan ve yorumların gösterilmesi, yorumların silinmesi.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-24 | Etkinlik değerlendirme | Etkinlik başladıktan sonra o etkinliğe aktif (ödenmiş, iptal edilmemiş) bileti olan müşteri 1-5 puan ve isteğe bağlı en fazla 500 karakter yorum bırakır. Her müşteri bir etkinliği bir kez değerlendirir. Etkinlik sayfasında ortalama puan (bir ondalık) ve yorumlar en yeniden eskiye görünür, yorumcunun soyadı baş harfiyle kısaltılır. Müşteri kendi yorumunu, admin her yorumu silebilir. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Etkinlik başladıktan sonra o etkinliğe aktif (ödenmiş, iptal edilmemiş) bileti olan müşteri 1-5 puan ve isteğe bağlı en fazla 500 karakter yorum bırakır.
- Her müşteri bir etkinliği bir kez değerlendirir; boşluktan oluşan yorum kaydedilmez.
- Hatalı puan (1-5 dışı, boş, sayı olmayan) bu adreste `400` değil, hata mesajıyla `302 /events/{id}#yorumlar` döner.
- Etkinlik sayfasında ortalama puan bir ondalıkla, yorumlar en yeniden eskiye görünür; yorumcunun soyadı baş harfiyle kısaltılır.
- Müşteri kendi yorumunu, admin her yorumu siler; adminin başkasının yorumunu silmesi işlem kaydına yazılır. Organizatör değerlendirme yapamaz ve silemez.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `POST /events/{id}/reviews` (`rating` 1-5, isteğe bağlı `comment`) | Müşteri | Her durumda `302 /events/{id}#yorumlar`. Başarılıysa yorum kaydedilir. Bilet yoksa, etkinlik başlamadıysa, ikinci yorumsa veya puan hatalıysa (1-5 dışı, boş ya da sayı olmayan; bu adres için 400 dönmez) yorum kaydedilmez ve hata mesajı gösterilir. Organizatör ve admin: `403` |
| `POST /reviews/{id}/delete` | Müşteri, admin | Kendi yorumu veya admin: `302 /events/{etkinlik id}#yorumlar`. Başkasının yorumu (müşteri): `403`. Olmayan yorum: `404`. Organizatör: `403` |

## Sayfalar

`templates/events/detail.html`

## Sınıflar

Paket: `com.eventify.review`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `Review` |
| Repository | `ReviewRepository` |
| Servis | `ReviewService` |
| Controller | `ReviewController` |
| Form ve veri nesnesi | `ReviewForm` |
| İstisna | `ReviewException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (8)

- [`ReviewServiceTest.add_beforeEventStarts_isRejected`](../../.github/prompts/ReviewServiceTest/add_beforeEventStarts_isRejected.prompt.md) · F-24 · Etkinlik başlamadan değerlendirme yapılamaz
- [`ReviewServiceTest.add_withoutPaidTicket_isRejected`](../../.github/prompts/ReviewServiceTest/add_withoutPaidTicket_isRejected.prompt.md) · F-24 · Etkinliğe ödenmiş bileti olmayan müşteri değerlendirme yapamaz
- [`ReviewServiceTest.add_secondTime_isRejected`](../../.github/prompts/ReviewServiceTest/add_secondTime_isRejected.prompt.md) · F-24 · Aynı etkinlik ikinci kez değerlendirilemez
- [`ReviewServiceTest.add_afterEventWithTicket_savesReview`](../../.github/prompts/ReviewServiceTest/add_afterEventWithTicket_savesReview.prompt.md) · F-24 · Bileti olan müşteri etkinlikten sonra puan ve yorum bırakır, boş yorum kaydedilmez
- [`ReviewServiceTest.delete_othersReview_isForbidden`](../../.github/prompts/ReviewServiceTest/delete_othersReview_isForbidden.prompt.md) · F-24, G-04 · Müşteri başkasının yorumunu silemez
- [`ReviewServiceTest.delete_byAdmin_recordsAudit`](../../.github/prompts/ReviewServiceTest/delete_byAdmin_recordsAudit.prompt.md) · F-24, F-25 · Admin her yorumu silebilir ve silme işlem kaydına yazılır
- [`ReviewServiceTest.delete_ownReview_withoutAudit`](../../.github/prompts/ReviewServiceTest/delete_ownReview_withoutAudit.prompt.md) · F-24 · Müşteri kendi yorumunu silebilir, bu işlem admin kaydına girmez
- [`ReviewServiceTest.average_andAuthorName`](../../.github/prompts/ReviewServiceTest/average_andAuthorName.prompt.md) · F-24 · Ortalama puan bir ondalığa yuvarlanır, yorumcunun soyadı kısaltılır

**Entegrasyon** (6)

- [`ReviewFlowIT.customerWithTicket_reviewsPastEvent`](../../.github/prompts/ReviewFlowIT/customerWithTicket_reviewsPastEvent.prompt.md) · F-24 · Bileti olan müşteri geçmiş etkinliğe puan ve yorum bırakır, yorum etkinlik sayfasında görünür
- [`ReviewFlowIT.customerWithoutTicket_cannotReview`](../../.github/prompts/ReviewFlowIT/customerWithoutTicket_cannotReview.prompt.md) · F-24 · Bileti olmayan müşteri değerlendirme yapamaz
- [`ReviewFlowIT.futureEvent_cannotBeReviewed`](../../.github/prompts/ReviewFlowIT/futureEvent_cannotBeReviewed.prompt.md) · F-24 · Henüz başlamamış etkinlik değerlendirilemez
- [`ReviewFlowIT.invalidRating_isRejected`](../../.github/prompts/ReviewFlowIT/invalidRating_isRejected.prompt.md) · F-24 · 1-5 dışındaki veya sayı olmayan puan kabul edilmez
- [`ReviewFlowIT.onlyAuthorOrAdmin_canDeleteReview`](../../.github/prompts/ReviewFlowIT/onlyAuthorOrAdmin_canDeleteReview.prompt.md) · F-24, F-25, G-04 · Başka müşteri yorumu silemez, admin silebilir ve işlem kaydına yazılır
- [`ReviewFlowIT.organizer_cannotPostReview`](../../.github/prompts/ReviewFlowIT/organizer_cannotPostReview.prompt.md) · F-24, G-02 · Organizatör değerlendirme gönderemez

**Uçtan uca** (1)

- [`ReviewJourneyE2E.customerReviews_adminDeletes_andSeesItInLog`](../../.github/prompts/ReviewJourneyE2E/customerReviews_adminDeletes_andSeesItInLog.prompt.md) · F-24, F-25 · Müşteri katıldığı etkinliği Biletlerim'den puanlar, admin yorumu siler ve işlem kaydında görür

## İlgili prompt

[prompts/09-review.md](../prompts/09-review.md)
