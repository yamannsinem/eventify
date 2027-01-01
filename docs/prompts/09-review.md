---
description: Adım 9 · Etkinlik değerlendirme, ortalama puan ve yorum silme (F-24)
---

# 09 · Değerlendirme

## Rol

Sen kullanıcı içeriği ve moderasyon kuralları olan bir özellik geliştiren backend geliştiricisisin.

## Görev

Etkinliğe katılan müşterinin etkinlikten sonra puan ve yorum bırakmasını, etkinlik sayfasında ortalama puan ve yorumların görünmesini, müşterinin kendi yorumunu ve adminin her yorumu silmesini sağlayan `ReviewService`, `ReviewController` ve sayfa bölümünü yaz.

## Bağlam

- Modül belgesi: [modules/review.md](../modules/review.md)
- Bilet durumu: [modules/ticketing.md](../modules/ticketing.md) (`PAID` bilet)
- İşlem kaydı: [modules/reporting.md](../modules/reporting.md)

## Kurallar

- `ReviewService.add(eventId, email, form)` kontrol sırası: etkinlik başlamış mı ("başlamadan" mesajı), müşterinin o etkinlikte `PAID` bileti var mı ("bileti olan" mesajı), daha önce değerlendirmiş mi. Hatalarda `ReviewException`.
- Yorum kırpılır; boş kalan yorum `null` kaydedilir. Puan 1-5, yorum en fazla 500 karakter (`ReviewForm`).
- Controller her durumda `302 /events/{id}#yorumlar` döner; başarıda `reviewSuccess`, hatada `reviewError` flash mesajı. Sayı olmayan ya da sınır dışı puan da `400` değil bu mesajla döner.
- `ReviewService.delete(reviewId, email, admin)` yorum başkasınınsa ve kullanıcı admin değilse `AccessDeniedException`; admin başkasının yorumunu silince `REVIEW_DELETED` işlem kaydı yazılır, müşterinin kendi yorumunu silmesi yazılmaz. Silinen yorumun etkinlik id'si döner.
- `average` bir ondalığa yuvarlar, yorum yoksa 0. `Review.getAuthorName()` soyadı baş harfiyle kısaltır ("Ayşe K.").
- Etkinlik sayfası `canReview` doğruysa `review-form` formunu gösterir; yorumlar en yeniden eskiye sıralanır.

## Kaçınılacaklar

- Organizatörün değerlendirme yapmasına ya da yorum silmesine izin vermek (`SecurityConfig` bunu `403` ile keser).
- Yorum metnini HTML olarak basmak; `th:text` kullanılır.

## Çıktı

`ReviewService`, `ReviewController`, `ReviewForm`, `ReviewException`, `events/detail.html` içindeki `#yorumlar` bölümü, yıldız puan girişi.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer.
- [ ] Bileti olmayan müşteri ve henüz başlamamış etkinlik için yorum kaydedilmez.
- [ ] Başka müşterinin yorumunu silme isteği `403` döner, yorum kalır.
