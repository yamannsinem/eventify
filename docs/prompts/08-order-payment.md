---
description: Adım 8 · Sipariş ve ödeme kaydı, kupon kullanımı, iade ve admin kupon yönetimi (F-21 – F-23)
---

# 08 · Sipariş, ödeme ve kupon

## Rol

Sen para hesaplarında yuvarlama ve iade kurallarına dikkat eden bir backend geliştiricisisin.

## Görev

Ödeme anında sipariş ve ödeme kaydı oluşturan `OrderService`'i, kupon doğrulayan `CouponService`'i, iptalde iadeyi, Siparişlerim sayfasını ve admin kupon yönetimini yaz.

## Bağlam

- Modül belgesi: [modules/order-payment.md](../modules/order-payment.md)
- Bilet ayırma ve iptal: [07-ticketing.md](07-ticketing.md)
- İşlem kaydı: [modules/reporting.md](../modules/reporting.md)

## Kurallar

- `OrderService.checkout(eventId, email, couponCode)` sırası: önce aktif ayırma aranır (yoksa `TicketException`, kupona bakılmaz); sonra kupon `CouponService.findUsable(code, subtotal)` ile doğrulanır; sonra biletler `markPaid` ile `EVT-` kodu alır, `TicketOrder` ve `Payment` kaydedilir.
- İndirim her bilet için `price * yüzde / 100` olarak hesaplanıp aşağı yuvarlanır; sipariş ara toplam, indirim ve toplamı ayrı tutar. Kuponun `usedCount` değeri bir artar.
- `findUsable` boş ya da `null` kodda `null` döner; olmayan, kapalı, süresi dolmuş (son gün dahil geçerli), tükenmiş kupon ve ücretsiz siparişte farklı Türkçe mesajlı `CouponException` fırlatır.
- Geçersiz kuponda ödeme yapılmaz, koltuklar `HELD` kalır, kullanıcı `302 /checkout/{id}` ile hata mesajını görür.
- `Payment` referansı `PAY-` ile başlar ve tekildir; tutar 0 ise `FREE`, değilse `CARD`.
- `OrderService.cancelTicket` bileti iptal eder ve siparişi varsa biletin ödenen tutarını iade eder: kalan aktif bilet varsa `PARTIALLY_REFUNDED`, yoksa `REFUNDED`. Siparişi olmayan eski bilette ödeme kaydına dokunulmaz.
- `CouponService.create` kodu kırpıp büyük harfe çevirir, aynı kodda `CouponException("code", …)`, geçmiş tarihte `CouponException("validUntil", …)` fırlatır; oluşturma, kapatma ve açma işlem kaydına yazılır.

## Kaçınılacaklar

- İndirimi toplam tutar üzerinden tek seferde hesaplamak (bilet başına yuvarlama kuralını bozar).
- Kupon doğrulanmadan biletleri ödenmiş işaretlemek.

## Çıktı

`OrderService`, `CouponService`, `OrderController`, `AdminCouponController`, `CouponForm`, `CouponException`, `tickets/checkout.html` kupon alanı, `orders/list.html`, `admin/coupons.html`, `DemoOrderInitializer`.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer.
- [ ] 333 TL'lik üç bilete %15 kupon: bilet başı 284 TL, toplam 852 TL, indirim 147 TL.
- [ ] İki biletten biri iptal edilince ödeme Kısmi iade, ikincisi de iptal edilince İade edildi olur.
