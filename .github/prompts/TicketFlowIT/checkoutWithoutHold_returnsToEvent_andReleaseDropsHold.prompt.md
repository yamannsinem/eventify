---
description: "F-12, F-13 · Ayrılmış koltuk yokken ödeme sayfası ve ödeme etkinliğe geri döner, koltuk seçimi iptal edilince ayırma kalkar"
---

# TicketFlowIT · checkoutWithoutHold_returnsToEvent_andReleaseDropsHold

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`TicketFlowIT` sınıfına `checkoutWithoutHold_returnsToEvent_andReleaseDropsHold` adlı test metodunu yaz. Test şunu doğrular: **Ayrılmış koltuk yokken ödeme sayfası ve ödeme etkinliğe geri döner, koltuk seçimi iptal edilince ayırma kalkar**

## Bağlam

- **F-12 · Geçici ayırma:** Seçilen koltuklar 10 dakika müşteriye ayrılır. Süre dolunca koltuk başka müşteriye açılır. Aynı koltuk iki kişiye satılamaz. Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır, yani kendi ayırdığı koltuğu tekrar seçebilir. Başka müşterinin ayırdığı koltuk seçilemez.
- **F-13 · Ödeme:** Demo ödeme ile ayrılan koltuklar bilete dönüşür, her biletin tekil kodu olur. Ayırma süresi dolmuşsa ödeme yapılamaz.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events/{id}/hold, /checkout, /tickets, /organizer/sales · TicketController + SalesController`
- Test dosyası: `src/test/java/com/eventify/integration/TicketFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin Gar Sahnesi'ndeki (5 x 10) yaklaşan 300 TL'lik "Hamlet" etkinliği vardır.

## Senaryo

- **Given** müşteri giriş yapmış, ayırdığı koltuk yok
- **When** ödeme sayfası açılır ve ödeme gönderilir; sonra C3 ayrılır ve `POST /checkout/{id}/release` gönderilir
- **Then**
  - ödeme sayfası ve ödeme `302 /events/{id}` ve hata mesajı döner
  - C3 için bir `HELD` bilet oluşur
  - iptal `302 /events/{id}` ve "Koltuk seçimin iptal edildi." mesajı verir, `HELD` bilet kalmaz

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Ayrılmış koltuk yokken ödeme sayfası ve ödeme etkinliğe geri döner, koltuk seçimi iptal edilince ayırma kalkar")` ve `@Tag("F-12")` `@Tag("F-13")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`TicketFlowIT` sınıfına eklenecek tek bir `checkoutWithoutHold_returnsToEvent_andReleaseDropsHold` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=TicketFlowIT#checkoutWithoutHold_returnsToEvent_andReleaseDropsHold'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
