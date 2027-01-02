---
description: "F-08 · Hatalı etkinlik formu hatalarıyla geri döner, bileti satılmış etkinliği ne organizatör ne admin silebilir"
---

# EventFlowIT · eventForm_errors_andEventWithTicketsCannotBeDeleted

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`EventFlowIT` sınıfına `eventForm_errors_andEventWithTicketsCannotBeDeleted` adlı test metodunu yaz. Test şunu doğrular: **Hatalı etkinlik formu hatalarıyla geri döner, bileti satılmış etkinliği ne organizatör ne admin silebilir**

## Bağlam

- **F-08 · Etkinlik yönetimi:** Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. İsteğe bağlı olarak ön sıralar (1. kategori) ve orta sıralar (2. kategori) için ayrı fiyat girilebilir. Bileti satılmış etkinlik silinemez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events, /organizer/events, /admin/events, /api/events · etkinlik controller'ları`
- Test dosyası: `src/test/java/com/eventify/integration/EventFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe (`ayse@eventify.local`), "Tiyatro" kategorisi, "Kent Tiyatrosu" sanatçısı, Ankara'daki "Gar Sahnesi" (8 x 16) ve Ayşe'nin yaklaşan "Hamlet" etkinliği vardır.

## Senaryo

- **Given** Ayşe'nin Hamlet etkinliği var
- **When** Ayşe boş ad ve -1 fiyatla yeni etkinlik, boş adla Hamlet güncellemesi gönderir; Hamlet'e ödenmiş A1 bileti eklenir, Ayşe ve admin silmeye çalışır; bilet kaldırılınca Ayşe siler
- **Then**
  - iki formda da `200` ve alan hataları, Hamlet'in adı değişmez
  - biletli etkinlikte organizatör `302 /organizer/events`, admin `302 /admin/events` ve hata mesajı alır, etkinlik durur
  - bilet yokken "Etkinlik silindi." mesajı gelir ve etkinlik silinir

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Hatalı etkinlik formu hatalarıyla geri döner, bileti satılmış etkinliği ne organizatör ne admin silebilir")` ve `@Tag("F-08")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`EventFlowIT` sınıfına eklenecek tek bir `eventForm_errors_andEventWithTicketsCannotBeDeleted` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventFlowIT#eventForm_errors_andEventWithTicketsCannotBeDeleted'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
