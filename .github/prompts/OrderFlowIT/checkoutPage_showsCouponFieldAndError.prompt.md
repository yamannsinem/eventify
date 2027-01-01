---
description: "F-22 · Ödeme sayfasında kupon alanı ve geçersiz kupon hatası görünür"
---

# OrderFlowIT · checkoutPage_showsCouponFieldAndError

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`OrderFlowIT` sınıfına `checkoutPage_showsCouponFieldAndError` adlı test metodunu yaz. Test şunu doğrular: **Ödeme sayfasında kupon alanı ve geçersiz kupon hatası görünür**

## Bağlam

- **F-22 · Kuponla ödeme:** Müşteri ödeme sayfasında kupon kodu yazabilir, kod büyük küçük harf ayırmaz. Kupon her bilet fiyatından yüzde indirim yapar, indirim her bilette tam liraya aşağı yuvarlanır. Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon veya ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir. Başarılı ödemede kuponun kullanım sayısı 1 artar.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/checkout/{id}/pay, /tickets/{id}/cancel, /orders · TicketController + OrderController`
- Test dosyası: `src/test/java/com/eventify/integration/OrderFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin yaklaşan 300 TL'lik "Hamlet" etkinliği ve %25 indirimli, 10 kullanım hakkı olan "KIS25" kuponu vardır. `hold(müşteri, koltuklar...)` koltukları `POST /events/{id}/hold` ile ayırır.

## Senaryo

- **Given** müşteri E1 koltuğunu ayırmış
- **When** ödeme sayfası "Kuponun süresi dolmuş." flash hatasıyla açılır
- **Then**
  - sayfada `id="coupon-code"` alanı ve hata mesajı görünür
  - KIS25 kuponu yerinde kalır

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Ödeme sayfasında kupon alanı ve geçersiz kupon hatası görünür")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`OrderFlowIT` sınıfına eklenecek tek bir `checkoutPage_showsCouponFieldAndError` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrderFlowIT#checkoutPage_showsCouponFieldAndError'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
