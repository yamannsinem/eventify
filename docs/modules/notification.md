# Modül · Takip ve bildirim

## Amaç

Müşterinin sanatçı ve kategori takip etmesi, etkinlikleri favoriye eklemesi, takip ettiği sanatçı ya da kategoride yeni etkinlik açılınca bildirim alması ve kişisel "Senin için" akışı.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-16 | Sanatçı takibi | Yalnızca müşteri takip eder. Aynı sanatçı ikinci kez takip edilse de tek kayıt olur. Sanatçı sayfasında takipçi sayısı görünür. Takip bırakılabilir. |
| F-17 | Kategori takibi | Müşteri kategori sayfasından kategoriyi takip eder ve bırakır. Takip ettikleri Takip ettiklerim sayfasında listelenir. |
| F-18 | Yeni etkinlik bildirimi | Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz. |
| F-19 | Favoriler | Müşteri etkinliği favoriye ekler, ikinci basışta çıkarır. Favoriler Favorilerim sayfasında listelenir. |
| F-20 | Kişisel akış | Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir. Ana sayfada ilk dördü görünür. |
| G-05 | Takip ve favori işlemlerinden sonra yalnızca site içi adrese yönlendirilir, dış siteye giden dönüş adresi yok sayılır. | Takip ve favori işlemlerinden sonra yalnızca site içi adrese yönlendirilir, dış siteye giden dönüş adresi yok sayılır. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Takip, favori ve bildirim yalnızca müşteriye açıktır; organizatör ve admin `403` alır, ziyaretçi giriş sayfasına yönlenir.
- Aynı sanatçı ya da kategori ikinci kez takip edilse de tek kayıt olur; takip bırakılabilir. Sanatçı sayfasında takipçi sayısı görünür.
- Favori butonu ilk basışta ekler, ikinci basışta çıkarır.
- Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider; ikisini birden takip eden müşteri tek bildirim alır.
- Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider; müşteri başkasının bildirimini açamaz. "Tümünü okundu işaretle" hepsini okundu yapar.
- Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir, ana sayfada ilk dördü görünür.
- İşlemden sonra yalnızca site içi `back` adresine dönülür; dış siteye giden adres yok sayılır.
- Etkinlik silinince ona ait bildirimler ve favoriler de silinir.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `GET /following`, `/favorites`, `/notifications`, `/for-you` | Müşteri | `200`. Organizatör ve admin: `403` |
| `GET /artists/{id}/follow` | Müşteri | `302 /artists/{id}`. Ziyaretçi: `302 /login` |
| `POST /follow/artists/{id}`, `/follow/artists/{id}/remove` (isteğe bağlı `back`) | Müşteri | `302 /artists/{id}` veya site içi `back` adresi. Diğer roller: `403` |
| `POST /follow/categories/{id}`, `/follow/categories/{id}/remove` (isteğe bağlı `back`) | Müşteri | `302 /following` veya site içi `back` adresi. Diğer roller: `403` |
| `POST /favorites/{eventId}` (isteğe bağlı `back`) | Müşteri | Ekler veya çıkarır: `302 /events/{eventId}` veya site içi `back` adresi. Diğer roller: `403` |
| `GET /notifications/{id}/open` | Müşteri | Kendi bildirimi: `302 /events/{etkinlik id}`. Başkasının bildirimi: `403` |
| `POST /notifications/read-all` | Müşteri | `302 /notifications` |

## Sayfalar

`templates/events/artist.html`, `templates/follow/following.html`, `templates/follow/favorites.html`, `templates/follow/notifications.html`, `templates/follow/for-you.html`

## Sınıflar

Paket: `com.eventify.follow`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `ArtistFollow`, `CategoryFollow`, `Favorite`, `Notification` |
| Repository | `ArtistFollowRepository`, `CategoryFollowRepository`, `FavoriteRepository`, `NotificationRepository` |
| Servis | `FollowService`, `NotificationService` |
| Controller | `FollowController`, `NotificationController` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (14)

- [`FollowServiceTest.followArtist_createsFollow`](../../.github/prompts/FollowServiceTest/followArtist_createsFollow.prompt.md) · F-16 · Sanatçı ilk kez takip edilince takip kaydı oluşur
- [`FollowServiceTest.followArtist_isIdempotent`](../../.github/prompts/FollowServiceTest/followArtist_isIdempotent.prompt.md) · F-16 · Zaten takip edilen sanatçı ikinci kez kaydedilmez
- [`FollowServiceTest.followArtist_unknownArtist_throwsNotFound`](../../.github/prompts/FollowServiceTest/followArtist_unknownArtist_throwsNotFound.prompt.md) · F-16 · Olmayan sanatçı takip edilemez
- [`FollowServiceTest.followCategory_isIdempotent`](../../.github/prompts/FollowServiceTest/followCategory_isIdempotent.prompt.md) · F-17 · Zaten takip edilen kategori ikinci kez kaydedilmez
- [`FollowServiceTest.toggleFavorite_addsWhenMissing`](../../.github/prompts/FollowServiceTest/toggleFavorite_addsWhenMissing.prompt.md) · F-19 · Favoride olmayan etkinlik favoriye eklenir
- [`FollowServiceTest.toggleFavorite_removesWhenPresent`](../../.github/prompts/FollowServiceTest/toggleFavorite_removesWhenPresent.prompt.md) · F-19 · Favorideki etkinliğe tekrar basılınca favoriden çıkar
- [`FollowServiceTest.feed_containsOnlyFollowedArtistsAndCategories`](../../.github/prompts/FollowServiceTest/feed_containsOnlyFollowedArtistsAndCategories.prompt.md) · F-20 · Senin için akışı yalnızca takip edilen sanatçı ve kategorinin etkinliklerini gösterir
- [`FollowServiceTest.feed_withoutFollows_isEmpty`](../../.github/prompts/FollowServiceTest/feed_withoutFollows_isEmpty.prompt.md) · F-20 · Hiçbir şey takip etmeyen müşterinin akışı boştur
- [`NotificationServiceTest.notifyFollowers_sendsOneNotificationPerCustomer`](../../.github/prompts/NotificationServiceTest/notifyFollowers_sendsOneNotificationPerCustomer.prompt.md) · F-18 · Sanatçıyı ve kategoriyi birlikte takip eden müşteriye tek bildirim gider
- [`NotificationServiceTest.notifyFollowers_withoutFollowers_sendsNothing`](../../.github/prompts/NotificationServiceTest/notifyFollowers_withoutFollowers_sendsNothing.prompt.md) · F-18 · Takipçisi olmayan etkinlik için bildirim oluşmaz
- [`NotificationServiceTest.open_ownNotification_marksRead`](../../.github/prompts/NotificationServiceTest/open_ownNotification_marksRead.prompt.md) · F-18 · Müşteri kendi bildirimini açınca bildirim okundu olur ve etkinliğe gider
- [`NotificationServiceTest.open_otherCustomersNotification_isDenied`](../../.github/prompts/NotificationServiceTest/open_otherCustomersNotification_isDenied.prompt.md) · F-18, G-04 · Başka müşterinin bildirimi açılamaz ve okunmamış kalır
- [`NotificationServiceTest.open_missingNotification_throwsNotFound`](../../.github/prompts/NotificationServiceTest/open_missingNotification_throwsNotFound.prompt.md) · F-18 · Olmayan bildirim açılmak istenirse bulunamadı hatası verilir
- [`NotificationServiceTest.markAllRead_marksEveryUnreadNotification`](../../.github/prompts/NotificationServiceTest/markAllRead_marksEveryUnreadNotification.prompt.md) · F-18 · Tümünü okundu işaretle, okunmamış bütün bildirimleri okundu yapar

**Entegrasyon** (11)

- [`FollowFlowIT.artistFollower_getsNotificationAndOpensIt`](../../.github/prompts/FollowFlowIT/artistFollower_getsNotificationAndOpensIt.prompt.md) · F-16, F-18 · Sanatçıyı takip eden müşteri, yeni etkinlik açılınca bildirim alır ve açınca okundu olur
- [`FollowFlowIT.categoryFollower_stopsGettingNotificationsAfterUnfollow`](../../.github/prompts/FollowFlowIT/categoryFollower_stopsGettingNotificationsAfterUnfollow.prompt.md) · F-17, F-18 · Kategori takibi bildirim getirir, takip bırakılınca yeni bildirim gelmez
- [`FollowFlowIT.unrelatedEvent_createsNoNotification`](../../.github/prompts/FollowFlowIT/unrelatedEvent_createsNoNotification.prompt.md) · F-18 · Takip edilmeyen sanatçı ve kategoride açılan etkinlik bildirim üretmez
- [`FollowFlowIT.customer_cannotOpenOthersNotification`](../../.github/prompts/FollowFlowIT/customer_cannotOpenOthersNotification.prompt.md) · F-18, G-04 · Müşteri başka müşterinin bildirimini açamaz
- [`FollowFlowIT.readAll_marksEverythingRead`](../../.github/prompts/FollowFlowIT/readAll_marksEverythingRead.prompt.md) · F-18 · Tümünü okundu işaretle bütün bildirimleri okundu yapar
- [`FollowFlowIT.favorite_toggle`](../../.github/prompts/FollowFlowIT/favorite_toggle.prompt.md) · F-19 · Favoriye eklenen etkinlik Favorilerim sayfasında görünür, ikinci basışta çıkar
- [`FollowFlowIT.forYou_showsOnlyUpcomingEventsOfFollowedArtists`](../../.github/prompts/FollowFlowIT/forYou_showsOnlyUpcomingEventsOfFollowedArtists.prompt.md) · F-20 · Senin için akışında takip edilen sanatçının yalnızca yaklaşan etkinlikleri çıkar
- [`FollowFlowIT.artistPage_showsFollowerCount`](../../.github/prompts/FollowFlowIT/artistPage_showsFollowerCount.prompt.md) · F-16 · Sanatçı sayfası takipçi sayısını ve takip durumunu gösterir
- [`FollowFlowIT.unsafeBackUrl_isIgnored`](../../.github/prompts/FollowFlowIT/unsafeBackUrl_isIgnored.prompt.md) · G-05 · Dış siteye yönlendiren dönüş adresleri yok sayılır
- [`FollowFlowIT.organizerAndAdmin_cannotFollow`](../../.github/prompts/FollowFlowIT/organizerAndAdmin_cannotFollow.prompt.md) · F-16, G-02 · Organizatör ve admin takip edemez, favori ekleyemez
- [`FollowFlowIT.deletingEvent_removesItsNotificationsAndFavorites`](../../.github/prompts/FollowFlowIT/deletingEvent_removesItsNotificationsAndFavorites.prompt.md) · F-18, F-19 · Admin etkinliği silince o etkinliğin bildirimleri ve favorileri de silinir

**Uçtan uca** (3)

- [`FollowJourneyE2E.customer_followsArtist_andOpensNotification`](../../.github/prompts/FollowJourneyE2E/customer_followsArtist_andOpensNotification.prompt.md) · F-16, F-18 · Ziyaretçi giriş yapıp sanatçıyı takip eder, yeni etkinlik açılınca zilden bildirimi açar
- [`FollowJourneyE2E.customer_addsAndRemovesFavorite`](../../.github/prompts/FollowJourneyE2E/customer_addsAndRemovesFavorite.prompt.md) · F-19 · Müşteri etkinliği favoriye ekler, Favorilerim sayfasında görür ve oradan çıkarır
- [`FollowJourneyE2E.customer_followsCategory_andSeesFeed`](../../.github/prompts/FollowJourneyE2E/customer_followsCategory_andSeesFeed.prompt.md) · F-17, F-20 · Müşteri kategoriyi takip eder, ana sayfada ve Senin için sayfasında o kategorinin etkinliklerini görür

## İlgili prompt

[prompts/10-notification.md](../prompts/10-notification.md)
