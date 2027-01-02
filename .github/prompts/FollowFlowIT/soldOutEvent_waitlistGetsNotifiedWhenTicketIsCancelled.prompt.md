---
description: "F-23, F-14 · Tükenen etkinlikte müşteri bekleme listesine girer, bilet iptal edilince bildirim alır ve listeden düşer"
---

# FollowFlowIT · soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`FollowFlowIT` sınıfına `soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled` adlı test metodunu yaz. Test şunu doğrular: **Tükenen etkinlikte müşteri bekleme listesine girer, bilet iptal edilince bildirim alır ve listeden düşer**

## Bağlam

- **F-23 · Bekleme listesi:** Müşteri tükenen ve henüz başlamamış etkinlikte bekleme listesine girer. Boş koltuk varken ya da satış kapanmışken giremez, ikinci kez girse de tek kayıt olur. Bir bilet iptal edilince listedeki herkese "koltuk açıldı" bildirimi gider ve etkinliğin listesi boşalır. Müşteri listeden çıkabilir, bekleme listeleri Takip ettiklerim sayfasında görünür. Organizatör ve admin listeye giremez.
- **F-14 · Biletlerim ve iptal:** Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/follow/**, /favorites, /notifications, /for-you, /artists/{id} · FollowController + NotificationController + WaitlistService`
- Test dosyası: `src/test/java/com/eventify/integration/FollowFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, "Konser" ve "Tiyatro" kategorileri, "Gri Kuşlar" ve "Kent Tiyatrosu" sanatçıları, Trabzon'da "Karadeniz Arena" vardır. `createEvent(ad, kategori, sanatçı)` organizatör olarak `POST /organizer/events` gönderir, `savedEvent(...)` doğrudan kaydeder.

## Senaryo

- **Given** İstanbul'da 1 x 2 koltuklu Kulis Sahne'de "Kulis Gecesi"; iki koltuk da ikinci müşteriye satılmış
- **When** müşteri etkinlik sayfasını açar ve `POST /follow/waitlist/{id}` gönderir, Takip ettiklerim'i açar; ikinci müşteri A1 biletini iptal eder
- **Then**
  - sayfada `waitlist-join` butonu görünür
  - listeye girince `302 /events/{id}` ve "Bekleme listesine eklendin" mesajı gelir
  - Takip ettiklerim'de `waitlist-row-{id}` görünür
  - iptalden sonra müşteriye "Kulis Gecesi etkinliğinde koltuk açıldı" bildirimi gider ve liste boşalır

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Tükenen etkinlikte müşteri bekleme listesine girer, bilet iptal edilince bildirim alır ve listeden düşer")` ve `@Tag("F-23")` `@Tag("F-14")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`FollowFlowIT` sınıfına eklenecek tek bir `soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowFlowIT#soldOutEvent_waitlistGetsNotifiedWhenTicketIsCancelled'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
