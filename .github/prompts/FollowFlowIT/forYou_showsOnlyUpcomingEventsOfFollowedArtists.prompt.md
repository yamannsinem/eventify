---
description: "F-20 · Senin için akışında takip edilen sanatçının yalnızca yaklaşan etkinlikleri çıkar"
---

# FollowFlowIT · forYou_showsOnlyUpcomingEventsOfFollowedArtists

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`FollowFlowIT` sınıfına `forYou_showsOnlyUpcomingEventsOfFollowedArtists` adlı test metodunu yaz. Test şunu doğrular: **Senin için akışında takip edilen sanatçının yalnızca yaklaşan etkinlikleri çıkar**

## Bağlam

- **F-20 · Kişisel akış:** Senin için sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini gösterir. Ana sayfada ilk dördü görünür.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/10-notification.md](../../../docs/prompts/10-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/follow/**, /favorites, /notifications, /for-you, /artists/{id} · FollowController + NotificationController`
- Test dosyası: `src/test/java/com/eventify/integration/FollowFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, "Konser" ve "Tiyatro" kategorileri, "Gri Kuşlar" ve "Kent Tiyatrosu" sanatçıları, Trabzon'da "Karadeniz Arena" vardır. `createEvent(ad, kategori, sanatçı)` organizatör olarak `POST /organizer/events` gönderir, `savedEvent(...)` doğrudan kaydeder.

## Senaryo

- **Given** Gri Kuşlar'ın yaklaşan ve geçmiş birer konseri, Kent Tiyatrosu'nun yaklaşan bir oyunu var; müşteri Gri Kuşlar'ı takip ediyor
- **When** müşteri `GET /for-you` açar
- **Then**
  - modelde 1 etkinlik olur
  - "Yaklaşan Konser" görünür, "Geçmiş Konser" ve "Başka Oyun" görünmez

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Senin için akışında takip edilen sanatçının yalnızca yaklaşan etkinlikleri çıkar")` ve `@Tag("F-20")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`FollowFlowIT` sınıfına eklenecek tek bir `forYou_showsOnlyUpcomingEventsOfFollowedArtists` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowFlowIT#forYou_showsOnlyUpcomingEventsOfFollowedArtists'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
