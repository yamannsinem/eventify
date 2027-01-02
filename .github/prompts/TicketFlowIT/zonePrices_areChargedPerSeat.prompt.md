---
description: "F-11, F-13 · Fiyat kategorili etkinlikte ödeme tutarı koltukların sıra fiyatlarının toplamıdır"
---

# TicketFlowIT · zonePrices_areChargedPerSeat

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`TicketFlowIT` sınıfına `zonePrices_areChargedPerSeat` adlı test metodunu yaz. Test şunu doğrular: **Fiyat kategorili etkinlikte ödeme tutarı koltukların sıra fiyatlarının toplamıdır**

## Bağlam

- **F-11 · Koltuk seçimi:** Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. Salon sıralara göre üç fiyat kategorisine ayrılır: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalanı 3. kategori (standart fiyat). Her koltuğun fiyatı kategorisinden gelir, fiyatı girilmemiş kategori standart fiyatı kullanır; ödeme tutarı seçilen koltukların fiyatları toplamıdır.
- **F-13 · Ödeme:** Demo ödeme ile ayrılan koltuklar bilete dönüşür, her biletin tekil kodu olur. Ayırma süresi dolmuşsa ödeme yapılamaz.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events/{id}/hold, /checkout, /tickets, /organizer/sales · TicketController + SalesController`
- Test dosyası: `src/test/java/com/eventify/integration/TicketFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin Gar Sahnesi'ndeki (5 x 10) yaklaşan 300 TL'lik "Hamlet" etkinliği vardır.

## Senaryo

- **Given** 5 sıralı salondaki 300 TL'lik Hamlet'e 1. kategori 900, 2. kategori 600 TL verilmiş; müşteri giriş yapmış
- **When** etkinlik sayfası açılır, A1 ve E10 için `POST /events/{id}/hold` ve ödeme sayfası istenir
- **Then**
  - etkinlik sayfasında "1. kategori" ve "₺900" görünür
  - ayırma `302 /checkout/{id}` döner
  - ödeme sayfasında toplam "₺1200" görünür (900 + 300)

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Fiyat kategorili etkinlikte ödeme tutarı koltukların sıra fiyatlarının toplamıdır")` ve `@Tag("F-11")` `@Tag("F-13")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`TicketFlowIT` sınıfına eklenecek tek bir `zonePrices_areChargedPerSeat` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=TicketFlowIT#zonePrices_areChargedPerSeat'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
