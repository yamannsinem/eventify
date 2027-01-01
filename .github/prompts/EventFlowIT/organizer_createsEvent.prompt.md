---
description: "F-08 · Organizatör yeni etkinlik oluşturur, etkinlik kendi adına kaydedilir"
---

# EventFlowIT · organizer_createsEvent

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`EventFlowIT` sınıfına `organizer_createsEvent` adlı test metodunu yaz. Test şunu doğrular: **Organizatör yeni etkinlik oluşturur, etkinlik kendi adına kaydedilir**

## Bağlam

- **F-08 · Etkinlik yönetimi:** Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. Bileti satılmış etkinlik silinemez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/06-event-catalog.md](../../../docs/prompts/06-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events, /organizer/events, /admin/events, /api/events · etkinlik controller'ları`
- Test dosyası: `src/test/java/com/eventify/integration/EventFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe (`ayse@eventify.local`), "Tiyatro" kategorisi, "Kent Tiyatrosu" sanatçısı, Ankara'daki "Gar Sahnesi" (8 x 16) ve Ayşe'nin yaklaşan "Hamlet" etkinliği vardır.

## Senaryo

- **Given** Ayşe organizatör olarak giriş yapmış
- **When** `POST /organizer/events` "Martı" adlı, ileri tarihli geçerli formla gönderilir
- **Then**
  - `302 /organizer/events` döner
  - etkinlik sayısı 2 olur ve yeni etkinlik Ayşe adına "Martı" olarak kaydedilir

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Organizatör yeni etkinlik oluşturur, etkinlik kendi adına kaydedilir")` ve `@Tag("F-08")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`EventFlowIT` sınıfına eklenecek tek bir `organizer_createsEvent` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventFlowIT#organizer_createsEvent'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
