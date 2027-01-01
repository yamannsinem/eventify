# Modül · Raporlama

## Amaç

Organizatörün kendi etkinliklerinin, adminin bütün etkinliklerin satış raporunu görmesi ve admin işlemlerinin işlem kaydında izlenmesi.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-15 | Satış raporu | Organizatör kendi etkinliklerinin satılan bilet, doluluk ve gelirini görür. Admin tüm etkinliklerinkini görür. |
| F-25 | İşlem kaydı | Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Satış raporu her etkinlik için satılan bilet, kapasite, doluluk ve geliri gösterir; toplam satılan bilet ve toplam gelir ayrıca verilir.
- Organizatör yalnızca kendi etkinliklerini, admin bütün etkinlikleri görür (`/organizer/sales`, `/admin/sales`).
- Rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman.
- İşlem kaydı sayfası son 200 kaydı en yeniden eskiye gösterir ve işlem türüne göre süzer; tanımsız tür `400` döner.
- Ayrıntı 300 karakterden uzunsa kısaltılır. Sistemde olmayan kullanıcı adına kayıt yazılmaz. Kayıtlar arayüzden silinemez.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /organizer`, `/organizer/events`, `/organizer/events/new`, `/organizer/artists`, `/organizer/venues`, `/organizer/sales` | Organizatör | `200`. Admin ve müşteri: `403` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/coupons`, `/admin/logs` | Admin | `200`. Diğer roller: `403` |
| `GET /admin/logs?action=...` (`ROLE_CHANGED`, `USER_LOCKED`, `USER_UNLOCKED`, `CATEGORY_CREATED`, `CATEGORY_DELETED`, `EVENT_DELETED`, `COUPON_CREATED`, `COUPON_ACTIVATED`, `COUPON_DEACTIVATED`, `REVIEW_DELETED`) | Admin | `200`. Tanımsız işlem türü: `400` |

## Sayfalar

`templates/organizer/sales.html`, `templates/admin/logs.html`

## Sınıflar

Paket: `com.eventify.audit`, `com.eventify.ticket`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `AuditAction`, `AuditLog` |
| Repository | `AuditLogRepository` |
| Servis | `AuditService` |
| Controller | `AdminAuditController`, `SalesController` |
| Form ve veri nesnesi | `SalesRow` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (9)

- [`AdminUserServiceTest.changeRole_otherUser_updatesRole`](../../.github/prompts/AdminUserServiceTest/changeRole_otherUser_updatesRole.prompt.md) · F-05, F-25 · Admin başka bir kullanıcının rolünü değiştirebilir ve işlem kayda geçer
- [`AuditServiceTest.record_savesActorActionAndTime`](../../.github/prompts/AuditServiceTest/record_savesActorActionAndTime.prompt.md) · F-25 · İşlem kaydı admini, işlemi, ayrıntıyı ve zamanı saklar
- [`AuditServiceTest.record_unknownActor_isIgnored`](../../.github/prompts/AuditServiceTest/record_unknownActor_isIgnored.prompt.md) · F-25 · Sistemde olmayan kullanıcı adına kayıt yazılmaz
- [`AuditServiceTest.latest_filtersByAction`](../../.github/prompts/AuditServiceTest/latest_filtersByAction.prompt.md) · F-25 · İşlem türü seçilirse yalnızca o türdeki kayıtlar listelenir
- [`AuditServiceTest.auditLog_truncatesLongDetail`](../../.github/prompts/AuditServiceTest/auditLog_truncatesLongDetail.prompt.md) · F-25 · 300 karakterden uzun ayrıntı kısaltılarak saklanır
- [`CouponServiceTest.create_normalizesCodeAndRecordsAudit`](../../.github/prompts/CouponServiceTest/create_normalizesCodeAndRecordsAudit.prompt.md) · F-21, F-25 · Kupon kodu büyük harfe çevrilerek kaydedilir ve işlem kaydına yazılır
- [`CouponServiceTest.setActive_false_deactivatesAndRecordsAudit`](../../.github/prompts/CouponServiceTest/setActive_false_deactivatesAndRecordsAudit.prompt.md) · F-21, F-25 · Admin kuponu kapatınca kupon pasif olur ve işlem kaydına yazılır
- [`EventServiceTest.delete_byAdmin_isAllowed`](../../.github/prompts/EventServiceTest/delete_byAdmin_isAllowed.prompt.md) · F-08, F-25 · Admin herhangi bir etkinliği silebilir ve silme işlem kaydına yazılır
- [`ReviewServiceTest.delete_byAdmin_recordsAudit`](../../.github/prompts/ReviewServiceTest/delete_byAdmin_recordsAudit.prompt.md) · F-24, F-25 · Admin her yorumu silebilir ve silme işlem kaydına yazılır

**Entegrasyon** (6)

- [`AdminCouponAuditIT.admin_createsCoupon`](../../.github/prompts/AdminCouponAuditIT/admin_createsCoupon.prompt.md) · F-21, F-25 · Admin kupon oluşturur, kod büyük harfle kaydedilir ve işlem kaydında görünür
- [`AdminCouponAuditIT.admin_deactivatesAndActivatesCoupon`](../../.github/prompts/AdminCouponAuditIT/admin_deactivatesAndActivatesCoupon.prompt.md) · F-21, F-25 · Admin kuponu kapatıp yeniden açabilir, iki işlem de kayda geçer
- [`AdminCouponAuditIT.auditLog_filtersByAction`](../../.github/prompts/AdminCouponAuditIT/auditLog_filtersByAction.prompt.md) · F-25 · Kullanıcı kilitleme kayda geçer, işlem türüne göre süzülebilir, tanımsız tür 400 döner
- [`AdminCouponAuditIT.nonAdmins_areForbidden`](../../.github/prompts/AdminCouponAuditIT/nonAdmins_areForbidden.prompt.md) · F-21, F-25, G-02 · Kupon ve işlem kaydı sayfalarını admin dışındaki roller açamaz
- [`ReviewFlowIT.onlyAuthorOrAdmin_canDeleteReview`](../../.github/prompts/ReviewFlowIT/onlyAuthorOrAdmin_canDeleteReview.prompt.md) · F-24, F-25, G-04 · Başka müşteri yorumu silemez, admin silebilir ve işlem kaydına yazılır
- [`TicketFlowIT.salesReport_showsSoldTicketsAndRevenue`](../../.github/prompts/TicketFlowIT/salesReport_showsSoldTicketsAndRevenue.prompt.md) · F-15 · Satış raporu satılan bilet sayısını ve geliri gösterir

**Uçtan uca** (4)

- [`AdminManagementJourneyE2E.admin_createsAndClosesCoupon_thenFiltersLog`](../../.github/prompts/AdminManagementJourneyE2E/admin_createsAndClosesCoupon_thenFiltersLog.prompt.md) · F-21, F-25 · Admin kupon oluşturur, kapatır ve işlem kaydını türüne göre süzer
- [`AdminManagementJourneyE2E.admin_managesCategoriesEventsAndSales`](../../.github/prompts/AdminManagementJourneyE2E/admin_managesCategoriesEventsAndSales.prompt.md) · F-09, F-08, F-15 · Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür
- [`OrganizerJourneyE2E.organizer_managesCatalogEditsEvent_andSeesSales`](../../.github/prompts/OrganizerJourneyE2E/organizer_managesCatalogEditsEvent_andSeesSales.prompt.md) · F-09, F-08, F-15 · Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür
- [`ReviewJourneyE2E.customerReviews_adminDeletes_andSeesItInLog`](../../.github/prompts/ReviewJourneyE2E/customerReviews_adminDeletes_andSeesItInLog.prompt.md) · F-24, F-25 · Müşteri katıldığı etkinliği Biletlerim'den puanlar, admin yorumu siler ve işlem kaydında görür

## İlgili prompt

[prompts/11-reporting.md](../prompts/11-reporting.md)
