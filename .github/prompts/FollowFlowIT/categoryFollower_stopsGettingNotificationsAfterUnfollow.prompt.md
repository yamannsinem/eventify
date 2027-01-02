---
description: "F-17, F-18 · Kategori takibi bildirim getirir, takip bırakılınca yeni bildirim gelmez"
---

# FollowFlowIT · categoryFollower_stopsGettingNotificationsAfterUnfollow

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`FollowFlowIT` sınıfına `categoryFollower_stopsGettingNotificationsAfterUnfollow` adlı test metodunu yaz. Test şunu doğrular: **Kategori takibi bildirim getirir, takip bırakılınca yeni bildirim gelmez**

## Bağlam

- **F-17 · Kategori takibi:** Müşteri kategori sayfasından kategoriyi takip eder ve bırakır. Takip ettikleri Takip ettiklerim sayfasında listelenir.
- **F-18 · Yeni etkinlik bildirimi:** Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/follow/**, /favorites, /notifications, /for-you, /artists/{id} · FollowController + NotificationController + WaitlistService`
- Test dosyası: `src/test/java/com/eventify/integration/FollowFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, "Konser" ve "Tiyatro" kategorileri, "Gri Kuşlar" ve "Kent Tiyatrosu" sanatçıları, Trabzon'da "Karadeniz Arena" vardır. `createEvent(ad, kategori, sanatçı)` organizatör olarak `POST /organizer/events` gönderir, `savedEvent(...)` doğrudan kaydeder.

## Senaryo

- **Given** müşteri Tiyatro kategorisini takip ediyor (`302 /events?category=Tiyatro`)
- **When** "Hamlet" oluşturulur, müşteri takibi bırakır, sonra "Martı" oluşturulur
- **Then**
  - Hamlet'ten sonra 1 okunmamış bildirim olur
  - takibi bırakma `302 /following` döner
  - Martı'dan sonra okunmamış bildirim 1 olarak kalır

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Kategori takibi bildirim getirir, takip bırakılınca yeni bildirim gelmez")` ve `@Tag("F-17")` `@Tag("F-18")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`FollowFlowIT` sınıfına eklenecek tek bir `categoryFollower_stopsGettingNotificationsAfterUnfollow` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowFlowIT#categoryFollower_stopsGettingNotificationsAfterUnfollow'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
