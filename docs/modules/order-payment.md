# Modül · Sipariş, ödeme ve kupon

## Amaç

Her ödemenin bir sipariş ve ödeme kaydı oluşturması, müşterinin kupon kodu kullanması, iptalde indirimli tutarın iade edilmesi ve adminin kuponları yönetmesi.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-21 | Kupon yönetimi | Admin kupon oluşturur: kod 4-20 harf veya rakamdır ve büyük harfe çevrilerek saklanır, indirim %1-90, kullanım hakkı 1-1000 arasındadır, son geçerlilik tarihi bugünden önce olamaz. Aynı kod ikinci kez oluşturulamaz. Admin kuponu kapatıp yeniden açabilir. |
| F-22 | Kuponla ödeme | Müşteri ödeme sayfasında kupon kodu yazabilir, kod büyük küçük harf ayırmaz. Kupon her bilet fiyatından yüzde indirim yapar, indirim her bilette tam liraya aşağı yuvarlanır. Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon veya ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir. Başarılı ödemede kuponun kullanım sayısı 1 artar. |
| F-23 | Sipariş ve ödeme kaydı | Her başarılı ödeme bir sipariş (biletler, ara toplam, indirim, ödenen tutar) ve tekil `PAY-` referanslı bir ödeme kaydı oluşturur. Ödenen tutar 0 ise ödeme yöntemi Ücretsiz, değilse Kart olur. Bilet iptal edilince o biletin indirimli tutarı iade edilir; siparişte iptal edilmemiş bilet kaldıysa ödeme Kısmi iade, hepsi iptal edildiyse İade edildi olur. Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Kupon kodu 4-20 harf veya rakamdır, büyük harfe çevrilerek saklanır; indirim %1-90, kullanım hakkı 1-1000, son geçerlilik günü bugünden önce olamaz. Aynı kod ikinci kez oluşturulamaz.
- Admin kuponu kapatıp yeniden açar; oluşturma, kapatma ve açma işlem kaydına yazılır.
- Müşteri ödeme sayfasında kupon yazar; kod büyük küçük harf ayırmaz, boş kod kupon kullanılmadı sayılır.
- Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon ya da ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir.
- İndirim her biletin fiyatından yüzde olarak düşülür ve tam liraya aşağı yuvarlanır; kuponun kullanım sayısı bir artar.
- Her başarılı ödeme bir sipariş (biletler, ara toplam, indirim, toplam) ve tekil `PAY-` referanslı bir ödeme kaydı oluşturur. Tutar 0 ise yöntem Ücretsiz, değilse Kart olur.
- Bilet iptalinde o biletin ödenen (indirimli) tutarı iade edilir; siparişte iptal edilmemiş bilet kaldıysa ödeme Kısmi iade, hepsi iptal edildiyse İade edildi olur.
- Siparişlerim sayfası yalnızca oturumdaki müşterinin siparişlerini listeler.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `POST /checkout/{id}/pay` (isteğe bağlı `couponCode`) | Müşteri | Önce ayrılmış koltuk aranır. Ayırma yoksa: `302 /events/{id}`, kupon kodu ne olursa olsun. Ayırma varsa ve kupon geçersizse: `302 /checkout/{id}` ve hata mesajı, ödeme yapılmaz. Başarılı: `302 /tickets` |
| `GET /orders` | Müşteri | `200`, yalnızca kendi siparişleri. Organizatör ve admin: `403` |
| `POST /admin/coupons` (`code`, `discountPercent`, `maxUses`, `validUntil` `yyyy-MM-dd`) | Admin | Başarılı: `302 /admin/coupons`. Aynı kod, sınır dışı değer veya geçmiş tarih: `200` |
| `POST /admin/coupons/{id}/deactivate`, `/admin/coupons/{id}/activate` | Admin | `302 /admin/coupons`. Olmayan kupon: `404` |
| `GET /admin/logs?action=...` (`ROLE_CHANGED`, `USER_LOCKED`, `USER_UNLOCKED`, `CATEGORY_CREATED`, `CATEGORY_DELETED`, `EVENT_DELETED`, `COUPON_CREATED`, `COUPON_ACTIVATED`, `COUPON_DEACTIVATED`, `REVIEW_DELETED`) | Admin | `200`. Tanımsız işlem türü: `400` |

## Sayfalar

`templates/tickets/checkout.html`, `templates/orders/list.html`, `templates/admin/coupons.html`

## Sınıflar

Paket: `com.eventify.order`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `Coupon`, `Payment`, `PaymentMethod`, `PaymentStatus`, `TicketOrder` |
| Repository | `CouponRepository`, `PaymentRepository`, `TicketOrderRepository` |
| Servis | `CouponService`, `OrderService` |
| Controller | `AdminCouponController`, `OrderController` |
| Form ve veri nesnesi | `CouponForm` |
| İstisna | `CouponException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (13)

- [`CouponServiceTest.create_normalizesCodeAndRecordsAudit`](../../.github/prompts/CouponServiceTest/create_normalizesCodeAndRecordsAudit.prompt.md) · F-21, F-25 · Kupon kodu büyük harfe çevrilerek kaydedilir ve işlem kaydına yazılır
- [`CouponServiceTest.create_duplicateCode_isRejected`](../../.github/prompts/CouponServiceTest/create_duplicateCode_isRejected.prompt.md) · F-21 · Aynı kupon kodu ikinci kez oluşturulamaz
- [`CouponServiceTest.create_pastDate_isRejected`](../../.github/prompts/CouponServiceTest/create_pastDate_isRejected.prompt.md) · F-21 · Son geçerlilik tarihi geçmiş bir gün olamaz, bugün olabilir
- [`CouponServiceTest.findUsable_rejectsUnusableCoupon`](../../.github/prompts/CouponServiceTest/findUsable_rejectsUnusableCoupon.prompt.md) · F-22 · Kullanılamayan kupon doğru mesajla reddedilir
- [`CouponServiceTest.findUsable_unknownOrBlankCode`](../../.github/prompts/CouponServiceTest/findUsable_unknownOrBlankCode.prompt.md) · F-22 · Olmayan kupon kodu reddedilir, boş kod kupon kullanılmadı sayılır
- [`CouponServiceTest.findUsable_onLastDay_isAccepted`](../../.github/prompts/CouponServiceTest/findUsable_onLastDay_isAccepted.prompt.md) · F-22 · Kupon son geçerlilik günü boyunca kullanılabilir
- [`CouponServiceTest.setActive_false_deactivatesAndRecordsAudit`](../../.github/prompts/CouponServiceTest/setActive_false_deactivatesAndRecordsAudit.prompt.md) · F-21, F-25 · Admin kuponu kapatınca kupon pasif olur ve işlem kaydına yazılır
- [`OrderServiceTest.checkout_paysTicketsAndCreatesOrderAndPayment`](../../.github/prompts/OrderServiceTest/checkout_paysTicketsAndCreatesOrderAndPayment.prompt.md) · F-13, F-23 · Ödeme biletleri tekil kodla aktif yapar, sipariş ve kart ödemesi kaydeder
- [`OrderServiceTest.checkout_withCoupon_appliesDiscount`](../../.github/prompts/OrderServiceTest/checkout_withCoupon_appliesDiscount.prompt.md) · F-22, F-23 · Geçerli kupon her bilete yüzde indirim uygular ve kullanım sayısını artırır
- [`OrderServiceTest.checkout_withCoupon_roundsDiscountDownPerTicket`](../../.github/prompts/OrderServiceTest/checkout_withCoupon_roundsDiscountDownPerTicket.prompt.md) · F-22 · Kupon indirimi her bilette tam liraya aşağı yuvarlanır
- [`OrderServiceTest.checkout_withInvalidCoupon_keepsHold`](../../.github/prompts/OrderServiceTest/checkout_withInvalidCoupon_keepsHold.prompt.md) · F-22 · Geçersiz kuponla ödeme yapılmaz, koltuklar ayrılmış kalır
- [`OrderServiceTest.checkout_freeEvent_recordsFreePayment`](../../.github/prompts/OrderServiceTest/checkout_freeEvent_recordsFreePayment.prompt.md) · F-23 · Ücretsiz etkinlikte ödeme 0 TL ve Ücretsiz yöntemiyle kaydedilir
- [`OrderServiceTest.cancelTicket_refundsPaidPrice`](../../.github/prompts/OrderServiceTest/cancelTicket_refundsPaidPrice.prompt.md) · F-14, F-23 · Bilet iptalinde indirimli tutar iade edilir, son bilet de iptal edilince ödeme tamamen iade olur

**Entegrasyon** (9)

- [`AdminCouponAuditIT.admin_createsCoupon`](../../.github/prompts/AdminCouponAuditIT/admin_createsCoupon.prompt.md) · F-21, F-25 · Admin kupon oluşturur, kod büyük harfle kaydedilir ve işlem kaydında görünür
- [`AdminCouponAuditIT.invalidCoupon_showsFormErrors`](../../.github/prompts/AdminCouponAuditIT/invalidCoupon_showsFormErrors.prompt.md) · F-21 · Aynı kod veya sınır dışı indirim oranıyla kupon oluşturulamaz, form hatayla tekrar gösterilir
- [`AdminCouponAuditIT.admin_deactivatesAndActivatesCoupon`](../../.github/prompts/AdminCouponAuditIT/admin_deactivatesAndActivatesCoupon.prompt.md) · F-21, F-25 · Admin kuponu kapatıp yeniden açabilir, iki işlem de kayda geçer
- [`AdminCouponAuditIT.nonAdmins_areForbidden`](../../.github/prompts/AdminCouponAuditIT/nonAdmins_areForbidden.prompt.md) · F-21, F-25, G-02 · Kupon ve işlem kaydı sayfalarını admin dışındaki roller açamaz
- [`OrderFlowIT.customer_paysWithCoupon`](../../.github/prompts/OrderFlowIT/customer_paysWithCoupon.prompt.md) · F-22, F-23 · Müşteri kuponla öder, indirimli sipariş ve ödeme kaydı oluşur, Siparişlerim sayfasında görünür
- [`OrderFlowIT.invalidCoupon_keepsHoldAndShowsError`](../../.github/prompts/OrderFlowIT/invalidCoupon_keepsHoldAndShowsError.prompt.md) · F-22 · Geçersiz kuponla ödeme yapılmaz, ödeme sayfasına hata ile dönülür ve koltuklar ayrılmış kalır
- [`OrderFlowIT.cancellingTickets_refundsPayment`](../../.github/prompts/OrderFlowIT/cancellingTickets_refundsPayment.prompt.md) · F-14, F-23 · İki biletten biri iptal edilince ödeme kısmi iade olur, ikincisi de iptal edilince iade edildi olur
- [`OrderFlowIT.ordersPage_showsOnlyOwnOrders`](../../.github/prompts/OrderFlowIT/ordersPage_showsOnlyOwnOrders.prompt.md) · F-23, G-04 · Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür
- [`OrderFlowIT.checkoutPage_showsCouponFieldAndError`](../../.github/prompts/OrderFlowIT/checkoutPage_showsCouponFieldAndError.prompt.md) · F-22 · Ödeme sayfasında kupon alanı ve geçersiz kupon hatası görünür

**Uçtan uca** (2)

- [`AdminManagementJourneyE2E.admin_createsAndClosesCoupon_thenFiltersLog`](../../.github/prompts/AdminManagementJourneyE2E/admin_createsAndClosesCoupon_thenFiltersLog.prompt.md) · F-21, F-25 · Admin kupon oluşturur, kapatır ve işlem kaydını türüne göre süzer
- [`OrderJourneyE2E.customer_paysWithCoupon_thenSeesOrderAndRefund`](../../.github/prompts/OrderJourneyE2E/customer_paysWithCoupon_thenSeesOrderAndRefund.prompt.md) · F-22, F-23, F-14 · Müşteri yanlış kuponda hata görür, doğru kuponla öder, Siparişlerim'de indirimi ve iadeyi görür

## İlgili prompt

[prompts/08-order-payment.md](../prompts/08-order-payment.md)
