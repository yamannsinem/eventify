---
description: "F-14, G-04 · Müşteri kendi biletini iptal eder, başka müşteri aynı bileti iptal edemez"
---

# TicketFlowIT · cancel_ownTicketOnly

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`TicketFlowIT` sınıfına `cancel_ownTicketOnly` adlı test metodunu yaz. Test şunu doğrular: **Müşteri kendi biletini iptal eder, başka müşteri aynı bileti iptal edemez**

## Bağlam

- **F-14 · Biletlerim ve iptal:** Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır.
- **G-04 · Güvenlik:** Kullanıcı başkasına ait bilet, etkinlik veya bildirim üzerinde işlem yapamaz (403).
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events/{id}/hold, /checkout, /tickets, /organizer/sales · TicketController + SalesController`
- Test dosyası: `src/test/java/com/eventify/integration/TicketFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin Gar Sahnesi'ndeki (5 x 10) yaklaşan 300 TL'lik "Hamlet" etkinliği vardır.

## Senaryo

- **Given** müşterinin 5 gün sonraki Hamlet için ödenmiş C3 bileti var
- **When** önce ikinci müşteri, sonra biletin sahibi `POST /tickets/{id}/cancel` gönderir
- **Then**
  - ikinci müşteri `403` alır ve bilet `PAID` kalır
  - sahibi `302 /tickets` ve bilet kodunu içeren başarı mesajı alır
  - bilet `CANCELLED` olur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Müşteri kendi biletini iptal eder, başka müşteri aynı bileti iptal edemez")` ve `@Tag("F-14")` `@Tag("G-04")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`TicketFlowIT` sınıfına eklenecek tek bir `cancel_ownTicketOnly` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=TicketFlowIT#cancel_ownTicketOnly'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
