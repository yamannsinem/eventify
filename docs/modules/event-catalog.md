# Modül · Etkinlik ve katalog

## Amaç

Etkinliklerin aranması ve görüntülenmesi, organizatörün kendi etkinliklerini, sanatçı ve mekanları yönetmesi, adminin kategorileri yönetmesi ve etkinliklerin REST API ile JSON olarak sunulması.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-06 | Etkinlik arama | Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride yapılır. Şehir, kategori, tarih (bu akşam, yarın, hafta sonu) ve ücretsiz filtreleri vardır. |
| F-07 | Etkinlik ve sanatçı sayfası | Etkinlik sayfasında tarih, mekan, fiyat ve salon planı görünür. Olmayan etkinlik için 404 döner. Sanatçı sayfasında sanatçının yaklaşan etkinlikleri listelenir. |
| F-08 | Etkinlik yönetimi | Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. Bileti satılmış etkinlik silinemez. |
| F-09 | Katalog yönetimi | Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı olamaz, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez. |
| F-10 | REST API | `GET /api/events` yaklaşan etkinlikleri JSON döner ve arama filtrelerini kabul eder. `GET /api/events/{id}` tek etkinliği döner, yoksa 404 verir. Giriş gerektirmez. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Listelerde yalnızca yaklaşan etkinlikler görünür.
- Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe harf farkı gözetmeden yapılır; şehir, kategori, tarih (bu akşam, yarın, hafta sonu) ve ücretsiz filtreleri vardır.
- Organizatör yalnızca kendi etkinliğini düzenler ve siler; başkasınınkine `403`. Admin her etkinliği siler.
- Etkinlik tarihi ileri bir tarih, fiyat 0-100000 TL arasında olur. Bileti satılmış etkinlik silinemez.
- Aynı isimde iki sanatçı olamaz. Mekanda 1-26 sıra ve sırada 1-40 koltuk olur.
- İçinde etkinlik olan kategori silinemez. Kategori ekleme ve silme, admin etkinlik silme işlem kaydına yazılır.
- Yeni etkinlik oluşturulunca sanatçının ve kategorinin takipçilerine bildirim gider (bkz. [notification](notification.md)).
- `GET /api/events` arama filtrelerini kabul eder, `GET /api/events/{id}` olmayan etkinlikte `404` döner; giriş gerekmez.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /`, `/events`, `/events/{id}`, `/artists/{id}`, `/destek`, `/iletisim`, `/login`, `/register` | Herkes | `200` |
| `GET /api/events`, `/api/events/{id}` | Herkes | `200` JSON, olmayan id için `404` |
| `GET /organizer`, `/organizer/events`, `/organizer/events/new`, `/organizer/artists`, `/organizer/venues`, `/organizer/sales` | Organizatör | `200`. Admin ve müşteri: `403` |
| `GET /organizer/events/{id}/edit` | Organizatör | Kendi etkinliği: `200`. Başkasının: `403` |
| `POST /organizer/events` (`title`, `description`, `categoryId`, `artistId`, `venueId`, `startsAt` `yyyy-MM-ddTHH:mm`, `price`, `imageName`) | Organizatör | Başarılı: `302 /organizer/events`. Hatalı (geçmiş tarih, negatif fiyat, boş ad): `200` |
| `POST /organizer/events/{id}/delete` | Organizatör | Kendi etkinliği: `302 /organizer/events`. Başkasının: `403` |
| `POST /organizer/artists` (`name`, `bio`) | Organizatör | Başarılı: `302 /organizer/artists`. Aynı isim veya boş ad: `200` |
| `POST /organizer/venues` (`name`, `city`, `rowCount`, `seatsPerRow`) | Organizatör | Başarılı: `302 /organizer/venues`. Sınır dışı değer: `200` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/coupons`, `/admin/logs` | Admin | `200`. Diğer roller: `403` |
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
| Form ve veri nesnesi | `ArtistForm`, `CategoryForm`, `EventForm`, `EventResponse`, `EventSearch`, `VenueForm` |
| İstisna | `CategoryInUseException`, `DuplicateNameException`, `EventAccessDeniedException`, `EventHasTicketsException`, `NotFoundException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (7)

- [`CatalogServiceTest.deleteCategory_withEvents_isRejected`](../../.github/prompts/CatalogServiceTest/deleteCategory_withEvents_isRejected.prompt.md) · F-09 · İçinde etkinlik olan kategori silinemez
- [`CatalogServiceTest.createArtist_withExistingName_isRejected`](../../.github/prompts/CatalogServiceTest/createArtist_withExistingName_isRejected.prompt.md) · F-09 · Aynı isimde ikinci sanatçı eklenemez
- [`EventServiceTest.search_matchesTitleArtistOrVenue_ignoringCase`](../../.github/prompts/EventServiceTest/search_matchesTitleArtistOrVenue_ignoringCase.prompt.md) · F-06 · Arama metni etkinlik adı, sanatçı, mekan, şehir veya kategoride büyük-küçük harf fark etmeden aranır
- [`EventServiceTest.search_filtersByDate`](../../.github/prompts/EventServiceTest/search_filtersByDate.prompt.md) · F-06 · Tarih filtresi: bu akşam, yarın, hafta sonu (bugün 22 Aralık 2026 Salı)
- [`EventServiceTest.update_byAnotherOrganizer_isDenied`](../../.github/prompts/EventServiceTest/update_byAnotherOrganizer_isDenied.prompt.md) · F-08, G-04 · Organizatör başka organizatörün etkinliğini güncelleyemez
- [`EventServiceTest.delete_byAdmin_isAllowed`](../../.github/prompts/EventServiceTest/delete_byAdmin_isAllowed.prompt.md) · F-08, F-25 · Admin herhangi bir etkinliği silebilir ve silme işlem kaydına yazılır
- [`EventServiceTest.delete_withSoldTickets_isRejected`](../../.github/prompts/EventServiceTest/delete_withSoldTickets_isRejected.prompt.md) · F-08 · Bilet satılmış etkinlik silinemez

**Entegrasyon** (5)

- [`EventFlowIT.visitor_searchesAndOpensEvent`](../../.github/prompts/EventFlowIT/visitor_searchesAndOpensEvent.prompt.md) · F-06, F-07 · Ziyaretçi etkinlik arar ve detay sayfasını açar, olmayan etkinlikte 404 alır
- [`EventFlowIT.organizer_createsEvent`](../../.github/prompts/EventFlowIT/organizer_createsEvent.prompt.md) · F-08 · Organizatör yeni etkinlik oluşturur, etkinlik kendi adına kaydedilir
- [`EventFlowIT.pastDate_isRejected`](../../.github/prompts/EventFlowIT/pastDate_isRejected.prompt.md) · F-08 · Geçmiş tarihli etkinlik oluşturulamaz, formda hata gösterilir
- [`EventFlowIT.otherOrganizer_isForbidden_adminCanDelete`](../../.github/prompts/EventFlowIT/otherOrganizer_isForbidden_adminCanDelete.prompt.md) · F-08, G-04 · Başka organizatörün etkinliği düzenlenemez ve silinemez (403), admin silebilir
- [`EventFlowIT.api_returnsEventsAsJson`](../../.github/prompts/EventFlowIT/api_returnsEventsAsJson.prompt.md) · F-10 · REST API etkinlikleri JSON olarak döner, olmayan etkinlikte 404 verir

**Uçtan uca** (4)

- [`AdminManagementJourneyE2E.admin_managesCategoriesEventsAndSales`](../../.github/prompts/AdminManagementJourneyE2E/admin_managesCategoriesEventsAndSales.prompt.md) · F-09, F-08, F-15 · Admin kategori ekler, bileti olmayan etkinliği siler ve satış raporunda satılan bileti görür
- [`EventJourneyE2E.visitor_searchesEvent_andOpensDetail`](../../.github/prompts/EventJourneyE2E/visitor_searchesEvent_andOpensDetail.prompt.md) · F-06, F-07 · Ziyaretçi ana sayfadan etkinlik arar, sonuçtan detay sayfasını açar
- [`EventJourneyE2E.organizer_createsEvent_andItIsListed`](../../.github/prompts/EventJourneyE2E/organizer_createsEvent_andItIsListed.prompt.md) · F-08 · Organizatör panelden yeni etkinlik oluşturur, etkinlik sitede listelenir
- [`OrganizerJourneyE2E.organizer_managesCatalogEditsEvent_andSeesSales`](../../.github/prompts/OrganizerJourneyE2E/organizer_managesCatalogEditsEvent_andSeesSales.prompt.md) · F-09, F-08, F-15 · Organizatör sanatçı ve mekan ekler, etkinliğinin fiyatını düzenler, satışlarını görür

## İlgili prompt

[prompts/06-event-catalog.md](../prompts/06-event-catalog.md)
