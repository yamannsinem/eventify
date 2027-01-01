---
description: "F-24 · 1-5 dışındaki veya sayı olmayan puan kabul edilmez"
---

# ReviewFlowIT · invalidRating_isRejected

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`ReviewFlowIT` sınıfına `invalidRating_isRejected` adlı parametreli test metodunu yaz. Test şunu doğrular: **1-5 dışındaki veya sayı olmayan puan kabul edilmez**

## Bağlam

- **F-24 · Etkinlik değerlendirme:** Etkinlik başladıktan sonra o etkinliğe aktif (ödenmiş, iptal edilmemiş) bileti olan müşteri 1-5 puan ve isteğe bağlı en fazla 500 karakter yorum bırakır. Her müşteri bir etkinliği bir kez değerlendirir. Etkinlik sayfasında ortalama puan (bir ondalık) ve yorumlar en yeniden eskiye görünür, yorumcunun soyadı baş harfiyle kısaltılır. Müşteri kendi yorumunu, admin her yorumu silebilir.
- Modül belgesi: [docs/modules/review.md](../../../docs/modules/review.md)
- Geliştirme prompt'u: [docs/prompts/09-review.md](../../../docs/prompts/09-review.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events/{id}/reviews, /reviews/{id}/delete · ReviewController`
- Test dosyası: `src/test/java/com/eventify/integration/ReviewFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteri Ali Can Yılmaz (`musteri@eventify.local`), diğer müşteri (`diger@eventify.local`), admin, 2 gün önce yapılmış "Sonbahar Caz Akşamı" (Ali'nin ödenmiş bileti var) ve henüz başlamamış bir etkinlik vardır.

## Senaryo

- **Given** Ali'nin geçmiş etkinlikte bileti var; puan parametredeki geçersiz değer
- **When** bu puanla değerlendirme gönderilir
- **Then**
  - `400` değil, `302 /events/{id}#yorumlar` ve "Puan 1 ile 5 arasında olmalı." mesajı döner
  - yorum kaydedilmez

## Test verisi

```java
@ValueSource(strings = {"0", "6", "abc", ""})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("1-5 dışındaki veya sayı olmayan puan kabul edilmez")` ve `@Tag("F-24")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`ReviewFlowIT` sınıfına eklenecek tek bir `invalidRating_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=ReviewFlowIT#invalidRating_isRejected'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
