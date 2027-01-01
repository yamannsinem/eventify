---
description: "F-08, G-04 · Başka organizatörün etkinliği düzenlenemez ve silinemez (403), admin silebilir"
---

# EventFlowIT · otherOrganizer_isForbidden_adminCanDelete

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`EventFlowIT` sınıfına `otherOrganizer_isForbidden_adminCanDelete` adlı test metodunu yaz. Test şunu doğrular: **Başka organizatörün etkinliği düzenlenemez ve silinemez (403), admin silebilir**

## Bağlam

- **F-08 · Etkinlik yönetimi:** Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. Bileti satılmış etkinlik silinemez.
- **G-04 · Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.:** Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/06-event-catalog.md](../../../docs/prompts/06-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events, /organizer/events, /admin/events, /api/events · etkinlik controller'ları`
- Test dosyası: `src/test/java/com/eventify/integration/EventFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe (`ayse@eventify.local`), "Tiyatro" kategorisi, "Kent Tiyatrosu" sanatçısı, Ankara'daki "Gar Sahnesi" (8 x 16) ve Ayşe'nin yaklaşan "Hamlet" etkinliği vardır.

## Senaryo

- **Given** Hamlet, Ayşe'nin etkinliği
- **When** başka bir organizatör Hamlet'in düzenleme sayfasını açar ve siler; sonra admin `POST /admin/events/{id}/delete` gönderir
- **Then**
  - organizatörün iki isteği `403` döner ve etkinlik kalır
  - admin isteği `302 /admin/events` döner ve etkinlik silinir

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Başka organizatörün etkinliği düzenlenemez ve silinemez (403), admin silebilir")` ve `@Tag("F-08")` `@Tag("G-04")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`EventFlowIT` sınıfına eklenecek tek bir `otherOrganizer_isForbidden_adminCanDelete` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventFlowIT#otherOrganizer_isForbidden_adminCanDelete'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
