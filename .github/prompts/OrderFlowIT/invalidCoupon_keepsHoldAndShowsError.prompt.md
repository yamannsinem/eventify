---
description: "F-22 · Geçersiz kuponla ödeme yapılmaz, ödeme sayfasına hata ile dönülür ve koltuklar ayrılmış kalır"
---

# OrderFlowIT · invalidCoupon_keepsHoldAndShowsError

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`OrderFlowIT` sınıfına `invalidCoupon_keepsHoldAndShowsError` adlı test metodunu yaz. Test şunu doğrular: **Geçersiz kuponla ödeme yapılmaz, ödeme sayfasına hata ile dönülür ve koltuklar ayrılmış kalır**

## Bağlam

- **F-22 · Kuponla ödeme:** Müşteri ödeme sayfasında kupon kodu yazabilir, kod büyük küçük harf ayırmaz. Kupon her bilet fiyatından yüzde indirim yapar, indirim her bilette tam liraya aşağı yuvarlanır. Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon veya ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir. Başarılı ödemede kuponun kullanım sayısı 1 artar.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/checkout/{id}/pay, /tickets/{id}/cancel, /orders · TicketController + OrderController`
- Test dosyası: `src/test/java/com/eventify/integration/OrderFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin yaklaşan 300 TL'lik "Hamlet" etkinliği ve %25 indirimli, 10 kullanım hakkı olan "KIS25" kuponu vardır. `hold(müşteri, koltuklar...)` koltukları `POST /events/{id}/hold` ile ayırır.

## Senaryo

- **Given** müşteri B1 koltuğunu ayırmış
- **When** olmayan bir kupon koduyla ödeme gönderilir
- **Then**
  - `302 /checkout/{id}` ve "Kupon kodu geçersiz." hata mesajı döner
  - sipariş oluşmaz, bilet `HELD` kalır

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Geçersiz kuponla ödeme yapılmaz, ödeme sayfasına hata ile dönülür ve koltuklar ayrılmış kalır")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`OrderFlowIT` sınıfına eklenecek tek bir `invalidCoupon_keepsHoldAndShowsError` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrderFlowIT#invalidCoupon_keepsHoldAndShowsError'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
