# Modül · Etkinlik ve katalog

## Amaç

Etkinliklerin aranması ve görüntülenmesi, organizatörün kendi etkinliklerini, sanatçı ve mekanları yönetmesi, adminin kategorileri yönetmesi ve etkinliklerin REST API ile JSON olarak sunulması.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-06 | Etkinlik arama | Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur. |
| F-07 | Etkinlik ve sanatçı sayfası | Etkinlik sayfasında tarih, mekan, fiyat ve salon planı görünür; fiyat kategorisi olan etkinlikte koltuklar kategorisine göre renklenir ve kategorilerin sıraları ile fiyatları gösterilir. Olmayan etkinlik için 404 döner. Sanatçı sayfasında sanatçının yaklaşan etkinlikleri listelenir. |
| F-08 | Etkinlik yönetimi | Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. İsteğe bağlı olarak ön sıralar (1. kategori) ve orta sıralar (2. kategori) için ayrı fiyat girilebilir. Bileti satılmış etkinlik silinemez. |
| F-09 | Katalog yönetimi | Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı ya da kategori olamaz (büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır), mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez. |
| F-10 | REST API | `GET /api/events` yaklaşan etkinlikleri JSON döner ve arama filtrelerini kabul eder. `GET /api/events/{id}` tek etkinliği döner, yoksa 404 verir. Giriş gerektirmez. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Listelerde yalnızca yaklaşan etkinlikler görünür. Arama veritabanında yapılır (`EventSpecifications`), sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri filtreleri korur. REST API (`searchAll`) sayfalama yapmaz.
- Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter farkı gözetmeden yapılır (ç, ğ, ı, ö, ş, ü yerine c, g, i, o, s, u yazılabilir); kategori ve ücretsiz filtreleri vardır.
- Şehir seçeneklerinde yalnızca yaklaşan etkinliği olan şehirler etkinlik sayısıyla, en kalabalıktan başlayarak listelenir (`EventService.cityCounts`).
- Tarih filtresi: bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı. Aralığın iki ucu dahildir, ters girilen tarihler yer değiştirir; aralık alanları yalnızca "Tarih aralığı seç" seçilince görünür.
- Organizatör yalnızca kendi etkinliğini düzenler ve siler; başkasınınkine `403`. Admin her etkinliği siler.
- Etkinlik tarihi ileri bir tarih, fiyat 0-100000 TL arasında olur. Ön sıralar (1. kategori) ve orta sıralar (2. kategori) için isteğe bağlı ayrı fiyat girilir; boş kategori standart fiyatı kullanır. Kartlarda en düşük fiyat gösterilir. Bileti satılmış etkinlik silinemez.
- Aynı isimde iki sanatçı ya da kategori olamaz; büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır (`TurkishText.sameName`). Mekanın şehri 81 il listesinden seçilir (`Provinces`). Mekanda 1-26 sıra ve sırada 1-40 koltuk olur.
- İçinde etkinlik olan kategori silinemez.
- Yeni etkinlik oluşturulunca sanatçının ve kategorinin takipçilerine bildirim gider (bkz. [notification](notification.md)).
- `GET /api/events` arama filtrelerini kabul eder, `GET /api/events/{id}` olmayan etkinlikte `404` döner; giriş gerekmez.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /`, `/events`, `/events/{id}`, `/artists/{id}`, `/destek`, `/iletisim`, `/kvkk`, `/login`, `/register` | Herkes | `200` |
| `GET /api/events`, `/api/events/{id}` | Herkes | `200` JSON, olmayan id için `404` |
| `GET /organizer`, `/organizer/events`, `/organizer/events/new`, `/organizer/artists`, `/organizer/venues`, `/organizer/sales` | Organizatör | `200`. Admin ve müşteri: `403` |
| `GET /organizer/events/{id}/edit` | Organizatör | Kendi etkinliği: `200`. Başkasının: `403` |
| `POST /organizer/events` (`title`, `description`, `categoryId`, `artistId`, `venueId`, `startsAt` `yyyy-MM-ddTHH:mm`, `price`, isteğe bağlı `frontPrice` ve `middlePrice`, `imageName`) | Organizatör | Başarılı: `302 /organizer/events`. Hatalı (geçmiş tarih, negatif fiyat, boş ad): `200` |
| `POST /organizer/events/{id}/delete` | Organizatör | Kendi etkinliği: `302 /organizer/events`. Başkasının: `403` |
| `POST /organizer/artists` (`name`, `bio`) | Organizatör | Başarılı: `302 /organizer/artists`. Aynı isim veya boş ad: `200` |
| `POST /organizer/venues` (`name`, `city`, `rowCount`, `seatsPerRow`) | Organizatör | Başarılı: `302 /organizer/venues`. Sınır dışı değer veya 81 ilden biri olmayan şehir: `200` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/applications` | Admin | `200`. Diğer roller: `403` |
| `POST /admin/categories` (`name`, `imageName`) | Admin | Başarılı: `302 /admin/categories`. Aynı isim: `200` |
| `POST /admin/categories/{id}/delete` | Admin | `302 /admin/categories` |
| `POST /admin/events/{id}/delete` | Admin | `302 /admin/events` |

## Sayfalar

`templates/index.html`, `templates/events/list.html`, `templates/events/detail.html`, `templates/events/artist.html`, `templates/fragments/event.html`, `templates/organizer/events.html`, `templates/organizer/event-form.html`, `templates/organizer/artists.html`, `templates/organizer/venues.html`, `templates/admin/categories.html`, `templates/admin/events.html`

## Sınıflar

Paket: `com.eventify.event`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `Artist`, `Category`, `Event`, `Venue` |
| Repository | `ArtistRepository`, `CategoryRepository`, `EventRepository`, `VenueRepository` |
| Servis | `CatalogService`, `EventService` |
| Controller | `AdminCategoryController`, `AdminEventController`, `EventApiController`, `EventController`, `OrganizerCatalogController`, `OrganizerEventController` |
| Form ve veri nesnesi | `ArtistForm`, `CategoryForm`, `CityCount`, `EventForm`, `EventResponse`, `EventSearch`, `EventSpecifications`, `PriceZone`, `Provinces`, `TurkishText`, `VenueForm` |
| İstisna | `CategoryInUseException`, `DuplicateNameException`, `EventAccessDeniedException`, `EventHasTicketsException`, `NotFoundException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (15)

- [`CatalogServiceTest.deleteCategory_withEvents_isRejected`](../../.github/prompts/CatalogServiceTest/deleteCategory_withEvents_isRejected.prompt.md) · F-09 · İçinde etkinlik olan kategori silinemez
- [`CatalogServiceTest.createArtist_withExistingName_isRejected`](../../.github/prompts/CatalogServiceTest/createArtist_withExistingName_isRejected.prompt.md) · F-09 · Aynı isimde ikinci sanatçı eklenemez; büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır
- [`CatalogServiceTest.createCategory_uniqueName_andUnknownImageFallsBack`](../../.github/prompts/CatalogServiceTest/createCategory_uniqueName_andUnknownImageFallsBack.prompt.md) · F-09 · Aynı isimde ikinci kategori eklenemez, listede olmayan görsel yerine varsayılan görsel kullanılır
- [`CatalogServiceTest.deleteCategory_withoutEvents_andBlankNameLookup`](../../.github/prompts/CatalogServiceTest/deleteCategory_withoutEvents_andBlankNameLookup.prompt.md) · F-09 · Etkinliği olmayan kategori silinir, boş isimle kategori aranmaz
- [`CatalogServiceTest.createArtist_trimsNameAndDropsBlankBio`](../../.github/prompts/CatalogServiceTest/createArtist_trimsNameAndDropsBlankBio.prompt.md) · F-09 · Sanatçı adı ve tanıtım yazısı kırpılarak kaydedilir, boş tanıtım yazısı saklanmaz
- [`EventServiceTest.cityCounts_listsCitiesWithUpcomingEvents_busiestFirst`](../../.github/prompts/EventServiceTest/cityCounts_listsCitiesWithUpcomingEvents_busiestFirst.prompt.md) · F-06 · Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak verir
- [`EventServiceTest.update_byAnotherOrganizer_isDenied`](../../.github/prompts/EventServiceTest/update_byAnotherOrganizer_isDenied.prompt.md) · F-08, G-04 · Organizatör başka organizatörün etkinliğini güncelleyemez
- [`EventServiceTest.delete_withSoldTickets_isRejected`](../../.github/prompts/EventServiceTest/delete_withSoldTickets_isRejected.prompt.md) · F-08 · Bilet satılmış etkinlik silinemez
- [`EventServiceTest.dateWindow_coversEachDateFilter`](../../.github/prompts/EventServiceTest/dateWindow_coversEachDateFilter.prompt.md) · F-06 · Tarih filtresi gün aralığına çevrilir: bugün, yarın, hafta sonu, bu hafta, bu ay, gelecek ay (bugün 22 Aralık 2026 Salı)
- [`EventServiceTest.weekendOnSunday_andDateRangeBothEnds`](../../.github/prompts/EventServiceTest/weekendOnSunday_andDateRangeBothEnds.prompt.md) · F-06 · Pazar günü hafta sonu o günün hafta sonudur; tarih aralığı iki ucu da kapsar, ters girilse de çalışır
- [`FormValidationTest.eventForm_priceBoundaries`](../../.github/prompts/FormValidationTest/eventForm_priceBoundaries.prompt.md) · F-08, F-11 · Etkinlik formu: standart, 1. ve 2. kategori fiyatı 0 ile 100000 TL arasında olmalı
- [`FormValidationTest.eventForm_startsAtMustBeInFuture`](../../.github/prompts/FormValidationTest/eventForm_startsAtMustBeInFuture.prompt.md) · F-08 · Etkinlik formu: tarih ileri bir tarih olmalı, etkinlik adı boş olamaz
- [`FormValidationTest.venueForm_rowAndSeatBoundaries`](../../.github/prompts/FormValidationTest/venueForm_rowAndSeatBoundaries.prompt.md) · F-09 · Mekan formu: 1-26 sıra (A-Z) ve sırada 1-40 koltuk olabilir
- [`TurkishTextTest.key_flattensTurkishLetters`](../../.github/prompts/TurkishTextTest/key_flattensTurkishLetters.prompt.md) · F-06, F-09 · Arama ve isim karşılaştırma anahtarı Türkçe harfleri, şapkalı harfleri ve büyük harfleri düz küçük harfe çevirir
- [`TurkishTextTest.sameName_ignoresCaseAndTurkishLetters`](../../.github/prompts/TurkishTextTest/sameName_ignoresCaseAndTurkishLetters.prompt.md) · F-09 · İki isim büyük küçük harf ve Türkçe karakter farkı gözetilmeden karşılaştırılır

**Entegrasyon** (15)

- [`EventFlowIT.visitor_searchesAndOpensEvent`](../../.github/prompts/EventFlowIT/visitor_searchesAndOpensEvent.prompt.md) · F-06, F-07 · Ziyaretçi etkinlik arar ve detay sayfasını açar, olmayan etkinlikte 404 alır
- [`EventFlowIT.visitor_filtersByCityAndDateRange`](../../.github/prompts/EventFlowIT/visitor_filtersByCityAndDateRange.prompt.md) · F-06 · Şehir listesi etkinlik sayısıyla gelir, tarih aralığı ve gelecek ay filtresi doğru etkinlikleri gösterir
- [`EventFlowIT.organizer_venueCity_mustBeAProvince`](../../.github/prompts/EventFlowIT/organizer_venueCity_mustBeAProvince.prompt.md) · F-09 · Mekan şehri 81 il listesinden seçilmeli, listede olmayan şehir kaydedilmez
- [`EventFlowIT.otherOrganizer_isForbidden_adminCanDelete`](../../.github/prompts/EventFlowIT/otherOrganizer_isForbidden_adminCanDelete.prompt.md) · F-08, G-04 · Başka organizatörün etkinliği düzenlenemez ve silinemez (403), admin silebilir
- [`EventFlowIT.api_returnsEventsAsJson`](../../.github/prompts/EventFlowIT/api_returnsEventsAsJson.prompt.md) · F-10 · REST API etkinlikleri JSON olarak döner, olmayan etkinlikte 404 verir
- [`EventFlowIT.eventForm_errors_andEventWithTicketsCannotBeDeleted`](../../.github/prompts/EventFlowIT/eventForm_errors_andEventWithTicketsCannotBeDeleted.prompt.md) · F-08 · Hatalı etkinlik formu hatalarıyla geri döner, bileti satılmış etkinliği ne organizatör ne admin silebilir
- [`EventFlowIT.admin_categories_uniqueName_andInUseCannotBeDeleted`](../../.github/prompts/EventFlowIT/admin_categories_uniqueName_andInUseCannotBeDeleted.prompt.md) · F-09 · Kategori adı tekrar edemez, içinde etkinlik olan kategori silinemez, boş kategori silinir
- [`EventFlowIT.organizer_artistName_mustBeUnique`](../../.github/prompts/EventFlowIT/organizer_artistName_mustBeUnique.prompt.md) · F-09 · Aynı isimde ikinci sanatçı eklenemez, boş ad kabul edilmez
- [`EventFlowIT.api_detail_returnsSingleEventWithPriceZones`](../../.github/prompts/EventFlowIT/api_detail_returnsSingleEventWithPriceZones.prompt.md) · F-10 · REST API tek etkinliği fiyat kategorileriyle birlikte JSON olarak döner
- [`EventFlowIT.visitor_pagesThroughResults_keepingFilters`](../../.github/prompts/EventFlowIT/visitor_pagesThroughResults_keepingFilters.prompt.md) · F-06 · 12'den fazla sonuçta liste sayfalara bölünür, sonraki sayfa linki filtreleri korur
- [`EventSearchIT.search_combinesTextCityCategoryAndFreeFilters`](../../.github/prompts/EventSearchIT/search_combinesTextCityCategoryAndFreeFilters.prompt.md) · F-06 · Arama filtreleri veritabanında birlikte uygulanır: metin, şehir, kategori ve yalnızca ücretsiz
- [`EventSearchIT.search_matchesTurkishLettersInDatabase`](../../.github/prompts/EventSearchIT/search_matchesTurkishLettersInDatabase.prompt.md) · F-06 · Arama etkinlik adı, sanatçı, mekan ve şehirde Türkçe harf, şapkalı harf ve büyük küçük harf farkı gözetmez
- [`EventSearchIT.search_filtersByDate`](../../.github/prompts/EventSearchIT/search_filtersByDate.prompt.md) · F-06 · Tarih filtresi veritabanında uygulanır, geçmiş etkinlik hiç listelenmez (bugün 22 Aralık 2026 Salı 12:00)
- [`EventSearchIT.search_dateRange_andWeekendOnSunday`](../../.github/prompts/EventSearchIT/search_dateRange_andWeekendOnSunday.prompt.md) · F-06 · Tarih aralığı iki ucu da dahil eder, ters girilse de çalışır; Pazar günü hafta sonu yalnızca o günü gösterir
- [`EventSearchIT.search_returnsTwelvePerPage_inDateOrder`](../../.github/prompts/EventSearchIT/search_returnsTwelvePerPage_inDateOrder.prompt.md) · F-06 · Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir, toplam sayı bütün sonuçları gösterir

**Uçtan uca** (4)

- [`AdminManagementJourneyE2E.admin_managesCategoriesEventsAndSales`](../../.github/prompts/AdminManagementJourneyE2E/admin_managesCategoriesEventsAndSales.prompt.md) · F-09, F-08, F-15 · Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür
- [`EventJourneyE2E.visitor_searchesEvent_andOpensDetail`](../../.github/prompts/EventJourneyE2E/visitor_searchesEvent_andOpensDetail.prompt.md) · F-06, F-07 · Ziyaretçi ana sayfadan etkinlik arar, sonuçtan detay sayfasını açar
- [`EventJourneyE2E.organizer_createsEvent_andItIsListed`](../../.github/prompts/EventJourneyE2E/organizer_createsEvent_andItIsListed.prompt.md) · F-08 · Organizatör panelden yeni etkinlik oluşturur, etkinlik sitede listelenir
- [`OrganizerJourneyE2E.organizer_managesCatalogEditsEvent_andSeesSales`](../../.github/prompts/OrganizerJourneyE2E/organizer_managesCatalogEditsEvent_andSeesSales.prompt.md) · F-09, F-08, F-15 · Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür

## İlgili prompt

[prompts/05-event-catalog.md](../prompts/05-event-catalog.md)
