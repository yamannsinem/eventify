---
description: "F-10 · REST API tek etkinliği fiyat kategorileriyle birlikte JSON olarak döner"
---

# EventFlowIT · api_detail_returnsSingleEventWithPriceZones

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`EventFlowIT` sınıfına `api_detail_returnsSingleEventWithPriceZones` adlı test metodunu yaz. Test şunu doğrular: **REST API tek etkinliği fiyat kategorileriyle birlikte JSON olarak döner**

## Bağlam

- **F-10 · REST API:** `GET /api/events` yaklaşan etkinlikleri JSON döner ve arama filtrelerini kabul eder. `GET /api/events/{id}` tek etkinliği döner, yoksa 404 verir. Giriş gerektirmez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events, /organizer/events, /admin/events, /api/events · etkinlik controller'ları`
- Test dosyası: `src/test/java/com/eventify/integration/EventFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe (`ayse@eventify.local`), "Tiyatro" kategorisi, "Kent Tiyatrosu" sanatçısı, Ankara'daki "Gar Sahnesi" (8 x 16) ve Ayşe'nin yaklaşan "Hamlet" etkinliği vardır.

## Senaryo

- **Given** Hamlet'e 1. kategori 750, 2. kategori 500 TL verilmiş
- **When** `GET /api/events/{id}` çağrılır
- **Then**
  - `200` JSON döner
  - `title` "Hamlet", `city` "Ankara", `frontPrice` 750, `middlePrice` 500, `price` 320 olur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("REST API tek etkinliği fiyat kategorileriyle birlikte JSON olarak döner")` ve `@Tag("F-10")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`EventFlowIT` sınıfına eklenecek tek bir `api_detail_returnsSingleEventWithPriceZones` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventFlowIT#api_detail_returnsSingleEventWithPriceZones'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
