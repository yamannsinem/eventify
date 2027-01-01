---
description: Adım 11 · Satış raporu ve admin işlem kaydı (F-15, F-25)
---

# 11 · Raporlama

## Rol

Sen yönetim raporları ve denetim kaydı geliştiren bir backend geliştiricisisin.

## Görev

Organizatör ve admin için satış raporu sayfalarını, admin işlemlerini kaydeden `AuditService`'i ve türe göre süzülebilen işlem kaydı sayfasını yaz.

## Bağlam

- Modül belgesi: [modules/reporting.md](../modules/reporting.md)
- İşlem kaydı yazan modüller: [05-role-management.md](05-role-management.md), [06-event-catalog.md](06-event-catalog.md), [08-order-payment.md](08-order-payment.md), [09-review.md](09-review.md)

## Kurallar

- `TicketService.salesReport(email, admin)` her etkinlik için bir `SalesRow` üretir: satılan bilet, kapasite, doluluk yüzdesi, gelir. Organizatör yalnızca kendi etkinliklerini, admin hepsini görür. Sayfa toplam satılan bilet ve toplam geliri de gösterir (`totalSold`, `totalRevenue`).
- `AuditService.record(actorEmail, action, detail)` admini e-postayla bulur; bulamazsa kayıt yazmaz. Zaman `Clock`'tan alınır, ayrıntı 300 karakterde kesilir.
- `AuditService.latest(action)` tür verilmezse son 200 kaydı, verilirse o türün son 200 kaydını en yeniden eskiye döner.
- `AdminAuditController` `action` parametresini `AuditAction` enum'una bağlar; tanımsız tür `400` döner.
- İşlem kaydı arayüzden silinemez; sayfada silme butonu yoktur.

## Kaçınılacaklar

- Raporu Java tarafında bütün biletleri belleğe çekip toplamak yerine gereksiz döngülerle sayfada hesaplamak.
- İşlem kaydına şifre ya da kişisel veri yazmak; ayrıntı yalnızca e-posta, ad, kod ve rol bilgisidir.

## Çıktı

`SalesController`, `SalesRow`, `TicketService.salesReport`, `AuditLog`, `AuditAction`, `AuditService`, `AdminAuditController`, `organizer/sales.html`, `admin/logs.html`.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer.
- [ ] İki bilet satılmış etkinlikte rapor 2 bilet ve doğru geliri gösterir.
- [ ] `USER_LOCKED` süzgecinde yalnızca kilitleme kayıtları görünür.
