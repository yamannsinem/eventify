---
description: "F-11 · Salonda olmayan koltuk seçilemez, müşteri etkinlik sayfasına hata mesajıyla döner"
---

# TicketFlowIT · seatOutsideVenue_isRejected

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`TicketFlowIT` sınıfına `seatOutsideVenue_isRejected` adlı parametreli test metodunu yaz. Test şunu doğrular: **Salonda olmayan koltuk seçilemez, müşteri etkinlik sayfasına hata mesajıyla döner**

## Bağlam

- **F-11 · Koltuk seçimi:** Yalnızca müşteri bilet alır. Tek seferde en az 1, en fazla 4 koltuk seçilir. Dolu koltuk, salonda olmayan koltuk veya başlamış etkinlik için ayırma yapılamaz. Salon sıralara göre üç fiyat kategorisine ayrılır: ilk üçte bir 1. kategori, ortadaki üçte bir 2. kategori, kalanı 3. kategori (standart fiyat). Her koltuğun fiyatı kategorisinden gelir, fiyatı girilmemiş kategori standart fiyatı kullanır; ödeme tutarı seçilen koltukların fiyatları toplamıdır.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events/{id}/hold, /checkout, /tickets, /organizer/sales · TicketController + SalesController`
- Test dosyası: `src/test/java/com/eventify/integration/TicketFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin Gar Sahnesi'ndeki (5 x 10) yaklaşan 300 TL'lik "Hamlet" etkinliği vardır.

## Senaryo

- **Given** müşteri giriş yapmış, salon 5 x 10; koltuk parametredeki değer (F1, A11, A0, Z)
- **When** `POST /events/{id}/hold` gönderilir
- **Then**
  - `302 /events/{id}#koltuklar` döner
  - flash hata mesajı "<koltuk> numaralı koltuk bu salonda yok." olur
  - bilet oluşmaz

## Test verisi

```java
@CsvSource({
        "F1, F1 numaralı koltuk bu salonda yok.",
        "A11, A11 numaralı koltuk bu salonda yok.",
        "A0, A0 numaralı koltuk bu salonda yok.",
        "Z, Z numaralı koltuk bu salonda yok."
})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Salonda olmayan koltuk seçilemez, müşteri etkinlik sayfasına hata mesajıyla döner")` ve `@Tag("F-11")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`TicketFlowIT` sınıfına eklenecek tek bir `seatOutsideVenue_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=TicketFlowIT#seatOutsideVenue_isRejected'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
