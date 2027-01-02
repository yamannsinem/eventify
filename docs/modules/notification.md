# Modül · Takip ve bildirim

## Amaç

Müşterinin sanatçı ve kategori takip etmesi, etkinlikleri favoriye eklemesi, takip ettiği sanatçı ya da kategoride yeni etkinlik açılınca bildirim alması, tükenen etkinlikte bekleme listesine girip koltuk açılınca haber alması ve kişisel "Senin için" akışı.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| F-16 | Sanatçı takibi | Yalnızca müşteri takip eder. Aynı sanatçı ikinci kez takip edilse de tek kayıt olur. Sanatçı sayfasında takipçi sayısı görünür. Takip bırakılabilir. |
| F-17 | Kategori takibi | Müşteri kategori sayfasından kategoriyi takip eder ve bırakır. Takip ettikleri Takip ettiklerim sayfasında listelenir. |
| F-18 | Yeni etkinlik bildirimi | Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz. |
| F-19 | Favoriler | Müşteri etkinliği favoriye ekler, ikinci basışta çıkarır. Favoriler Favorilerim sayfasında listelenir. |
| F-20 | Kişisel akış | Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir. Ana sayfada ilk beşi görünür. |
| F-23 | Bekleme listesi | Müşteri tükenen ve henüz başlamamış etkinlikte bekleme listesine girer. Boş koltuk varken ya da satış kapanmışken giremez, ikinci kez girse de tek kayıt olur. Bir bilet iptal edilince listedeki herkese "koltuk açıldı" bildirimi gider ve etkinliğin listesi boşalır. Müşteri listeden çıkabilir, bekleme listeleri Takip ettiklerim sayfasında görünür. Organizatör ve admin listeye giremez. |
| G-05 | Güvenlik | Takip ve favori işlemlerinden sonra yalnızca site içi adrese yönlendirilir, dış siteye giden dönüş adresi yok sayılır. Ters eğik çizgi, boşluk ya da kontrol karakteri, kodlanmış eğik çizgi (`%2F`, `%5C`) içeren dönüş adresi de yok sayılır. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- Takip, favori ve bildirim yalnızca müşteriye açıktır; organizatör ve admin `403` alır, ziyaretçi giriş sayfasına yönlenir.
- Aynı sanatçı ya da kategori ikinci kez takip edilse de tek kayıt olur; takip bırakılabilir. Sanatçı sayfasında takipçi sayısı görünür.
- Favori butonu ilk basışta ekler, ikinci basışta çıkarır.
- Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider; ikisini birden takip eden müşteri tek bildirim alır.
- Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider; müşteri başkasının bildirimini açamaz. "Tümünü okundu işaretle" hepsini okundu yapar.
- Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir, ana sayfada ilk beşi görünür.
- İşlemden sonra yalnızca site içi `back` adresine dönülür; dış siteye giden, ters eğik çizgi, boşluk, kontrol karakteri ya da kodlanmış eğik çizgi içeren adres yok sayılır.
- Bekleme listesine yalnızca müşteri, yalnızca tükenmiş ve başlamamış etkinlikte girer; ikinci giriş yeni kayıt açmaz. Bilet iptal edilince `TicketService` `SeatReleasedEvent` yayınlar, `WaitlistService` listedeki herkese "koltuk açıldı" bildirimi yazar ve listeyi boşaltır. Listeler Takip ettiklerim sayfasında görünür.
- Etkinlik silinince ona ait bildirimler, favoriler ve bekleme listesi kayıtları da silinir.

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
| `POST /follow/waitlist/{eventId}` | Müşteri | `302 /events/{eventId}`. Boş koltuk varken ya da satış kapalıyken hata mesajı. Diğer roller: `403` |
| `POST /follow/waitlist/{eventId}/remove` (isteğe bağlı `back`) | Müşteri | `302 /events/{eventId}` veya site içi `back` adresi |

## Sayfalar

`templates/events/artist.html`, `templates/events/detail.html`, `templates/follow/following.html`, `templates/follow/favorites.html`, `templates/follow/notifications.html`, `templates/follow/for-you.html`

## Sınıflar

Paket: `com.eventify.follow`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `ArtistFollow`, `CategoryFollow`, `Favorite`, `Notification`, `WaitlistEntry` |
| Repository | `ArtistFollowRepository`, `CategoryFollowRepository`, `FavoriteRepository`, `NotificationRepository`, `WaitlistRepository` |
| Servis | `FollowService`, `NotificationService`, `WaitlistService` |
| Controller | `FollowController`, `NotificationController` |
| İstisna | `WaitlistException` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (15)

- [`FollowServiceTest.followArtist_isIdempotent`](../../.github/prompts/FollowServiceTest/followArtist_isIdempotent.prompt.md) · F-16 · Zaten takip edilen sanatçı ikinci kez kaydedilmez
- [`FollowServiceTest.followArtist_unknownArtist_throwsNotFound`](../../.github/prompts/FollowServiceTest/followArtist_unknownArtist_throwsNotFound.prompt.md) · F-16 · Olmayan sanatçı takip edilemez
- [`FollowServiceTest.toggleFavorite_addsWhenMissing`](../../.github/prompts/FollowServiceTest/toggleFavorite_addsWhenMissing.prompt.md) · F-19 · Favoride olmayan etkinlik favoriye eklenir
- [`FollowServiceTest.toggleFavorite_removesWhenPresent`](../../.github/prompts/FollowServiceTest/toggleFavorite_removesWhenPresent.prompt.md) · F-19 · Favorideki etkinliğe tekrar basılınca favoriden çıkar
- [`FollowServiceTest.feed_containsOnlyFollowedArtistsAndCategories`](../../.github/prompts/FollowServiceTest/feed_containsOnlyFollowedArtistsAndCategories.prompt.md) · F-20 · Senin için akışı yalnızca takip edilen sanatçı ve kategorinin etkinliklerini gösterir
- [`FollowServiceTest.followCategory_isIdempotent`](../../.github/prompts/FollowServiceTest/followCategory_isIdempotent.prompt.md) · F-17 · Zaten takip edilen kategori ikinci kez kaydedilmez
- [`NotificationServiceTest.notifyFollowers_sendsOneNotificationPerCustomer`](../../.github/prompts/NotificationServiceTest/notifyFollowers_sendsOneNotificationPerCustomer.prompt.md) · F-18 · Sanatçıyı ve kategoriyi birlikte takip eden müşteriye tek bildirim gider
- [`NotificationServiceTest.open_ownNotification_marksRead`](../../.github/prompts/NotificationServiceTest/open_ownNotification_marksRead.prompt.md) · F-18 · Müşteri kendi bildirimini açınca bildirim okundu olur ve etkinliğe gider
- [`NotificationServiceTest.open_otherCustomersNotification_isDenied`](../../.github/prompts/NotificationServiceTest/open_otherCustomersNotification_isDenied.prompt.md) · F-18, G-04 · Başka müşterinin bildirimi açılamaz ve okunmamış kalır
- [`NotificationServiceTest.markAllRead_marksEveryUnreadNotification`](../../.github/prompts/NotificationServiceTest/markAllRead_marksEveryUnreadNotification.prompt.md) · F-18 · Tümünü okundu işaretle, okunmamış bütün bildirimleri okundu yapar
- [`TicketServiceTest.cancel_releasesSeatForWaitlist`](../../.github/prompts/TicketServiceTest/cancel_releasesSeatForWaitlist.prompt.md) · F-14, F-23, G-04 · İptal edilen bilet koltuğu bekleme listesine açar, iptal edilemeyen bilette haber gitmez; başkasının bileti iptal edilemez
- [`WaitlistServiceTest.join_onlyWhenSoldOut_andOnlyOnce`](../../.github/prompts/WaitlistServiceTest/join_onlyWhenSoldOut_andOnlyOnce.prompt.md) · F-23 · Boş koltuk varken listeye girilemez; tükenince girilir, ikinci kez girmek yeni kayıt açmaz
- [`WaitlistServiceTest.join_afterEventStarted_isRejected`](../../.github/prompts/WaitlistServiceTest/join_afterEventStarted_isRejected.prompt.md) · F-23 · Başlamış etkinliğin bekleme listesine girilemez
- [`WaitlistServiceTest.seatReleased_notifiesEveryoneOnList_andClearsIt`](../../.github/prompts/WaitlistServiceTest/seatReleased_notifiesEveryoneOnList_andClearsIt.prompt.md) · F-23 · Koltuk açılınca listedeki herkese bildirim gider ve liste temizlenir
- [`WaitlistServiceTest.leave_removesOwnEntryOnly`](../../.github/prompts/WaitlistServiceTest/leave_removesOwnEntryOnly.prompt.md) · F-23 · Listeden çıkan müşterinin kaydı silinir, listede olmayan için işlem yapılmaz

**Entegrasyon** (7)

- [`FollowFlowIT.soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled`](../../.github/prompts/FollowFlowIT/soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled.prompt.md) · F-23, F-14 · Tükenen etkinlikte müşteri bekleme listesine girer, bilet iptal edilince bildirim alır ve listeden düşer
- [`FollowFlowIT.waitlist_onlyForCustomers_andOnlyWhenSoldOut`](../../.github/prompts/FollowFlowIT/waitlist_onlyForCustomers_andOnlyWhenSoldOut.prompt.md) · F-23, G-02 · Bekleme listesi yalnızca müşteriye ve yalnızca tükenen etkinlikte açıktır, listeden çıkış site içine döner
- [`FollowFlowIT.artistFollower_getsNotificationAndOpensIt`](../../.github/prompts/FollowFlowIT/artistFollower_getsNotificationAndOpensIt.prompt.md) · F-16, F-18 · Sanatçıyı takip eden müşteri, yeni etkinlik açılınca bildirim alır ve açınca okundu olur
- [`FollowFlowIT.readAllNotifications_andUnfollowArtist`](../../.github/prompts/FollowFlowIT/readAllNotifications_andUnfollowArtist.prompt.md) · F-16, F-18 · Müşteri bütün bildirimlerini tek seferde okundu yapar, sanatçı takibini bırakınca site içi sayfaya döner
- [`FollowFlowIT.categoryFollower_stopsGettingNotificationsAfterUnfollow`](../../.github/prompts/FollowFlowIT/categoryFollower_stopsGettingNotificationsAfterUnfollow.prompt.md) · F-17, F-18 · Kategori takibi bildirim getirir, takip bırakılınca yeni bildirim gelmez
- [`FollowFlowIT.unsafeBackUrl_isIgnored`](../../.github/prompts/FollowFlowIT/unsafeBackUrl_isIgnored.prompt.md) · G-05 · Dış siteye yönlendiren dönüş adresleri yok sayılır
- [`FollowFlowIT.favorite_toggle`](../../.github/prompts/FollowFlowIT/favorite_toggle.prompt.md) · F-19 · Favoriye eklenen etkinlik Favorilerim sayfasında görünür, ikinci basışta çıkar

**Uçtan uca** (4)

- [`FollowJourneyE2E.customer_followsArtist_andOpensNotification`](../../.github/prompts/FollowJourneyE2E/customer_followsArtist_andOpensNotification.prompt.md) · F-16, F-18 · Ziyaretçi giriş yapıp sanatçıyı takip eder, yeni etkinlik açılınca zilden bildirimi açar
- [`FollowJourneyE2E.customer_addsAndRemovesFavorite`](../../.github/prompts/FollowJourneyE2E/customer_addsAndRemovesFavorite.prompt.md) · F-19 · Müşteri etkinliği favoriye ekler, Favorilerim sayfasında görür ve oradan çıkarır
- [`FollowJourneyE2E.customer_followsCategory_andSeesFeed`](../../.github/prompts/FollowJourneyE2E/customer_followsCategory_andSeesFeed.prompt.md) · F-17, F-20 · Müşteri kategoriyi takip eder, ana sayfada ve Senin için sayfasında o kategorinin etkinliklerini görür
- [`FollowJourneyE2E.customer_joinsWaitlist_andIsNotifiedWhenSeatOpens`](../../.github/prompts/FollowJourneyE2E/customer_joinsWaitlist_andIsNotifiedWhenSeatOpens.prompt.md) · F-23 · Müşteri tükenen etkinlikte bekleme listesine girer, başka müşteri biletini iptal edince bildirimle haber alır

## İlgili prompt

[prompts/07-notification.md](../prompts/07-notification.md)
