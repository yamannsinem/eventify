---
description: "F-16, G-02 · Organizatör ve admin takip edemez, favori ekleyemez"
---

# FollowFlowIT · organizerAndAdmin_cannotFollow

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`FollowFlowIT` sınıfına `organizerAndAdmin_cannotFollow` adlı test metodunu yaz. Test şunu doğrular: **Organizatör ve admin takip edemez, favori ekleyemez**

## Bağlam

- **F-16 · Sanatçı takibi:** Yalnızca müşteri takip eder. Aynı sanatçı ikinci kez takip edilse de tek kayıt olur. Sanatçı sayfasında takipçi sayısı görünür. Takip bırakılabilir.
- **G-02 · Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir.:** Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/10-notification.md](../../../docs/prompts/10-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/follow/**, /favorites, /notifications, /for-you, /artists/{id} · FollowController + NotificationController`
- Test dosyası: `src/test/java/com/eventify/integration/FollowFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, "Konser" ve "Tiyatro" kategorileri, "Gri Kuşlar" ve "Kent Tiyatrosu" sanatçıları, Trabzon'da "Karadeniz Arena" vardır. `createEvent(ad, kategori, sanatçı)` organizatör olarak `POST /organizer/events` gönderir, `savedEvent(...)` doğrudan kaydeder.

## Senaryo

- **Given** organizatör ve admin hesapları, "Kuğu Gölü" etkinliği
- **When** organizatör sanatçı takip eder, admin kategori takip eder, organizatör favori ekler
- **Then**
  - üç istek de `403` döner
  - takip ve favori tablolarında kayıt oluşmaz

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Organizatör ve admin takip edemez, favori ekleyemez")` ve `@Tag("F-16")` `@Tag("G-02")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`FollowFlowIT` sınıfına eklenecek tek bir `organizerAndAdmin_cannotFollow` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowFlowIT#organizerAndAdmin_cannotFollow'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
