---
description: "F-22, F-23 · Müşteri kuponla öder, indirimli sipariş ve ödeme kaydı oluşur, Siparişlerim sayfasında görünür"
---

# OrderFlowIT · customer_paysWithCoupon

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`OrderFlowIT` sınıfına `customer_paysWithCoupon` adlı test metodunu yaz. Test şunu doğrular: **Müşteri kuponla öder, indirimli sipariş ve ödeme kaydı oluşur, Siparişlerim sayfasında görünür**

## Bağlam

- **F-22 · Kuponla ödeme:** Müşteri ödeme sayfasında kupon kodu yazabilir, kod büyük küçük harf ayırmaz. Kupon her bilet fiyatından yüzde indirim yapar, indirim her bilette tam liraya aşağı yuvarlanır. Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon veya ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir. Başarılı ödemede kuponun kullanım sayısı 1 artar.
- **F-23 · Sipariş ve ödeme kaydı:** Her başarılı ödeme bir sipariş (biletler, ara toplam, indirim, ödenen tutar) ve tekil `PAY-` referanslı bir ödeme kaydı oluşturur. Ödenen tutar 0 ise ödeme yöntemi Ücretsiz, değilse Kart olur. Bilet iptal edilince o biletin indirimli tutarı iade edilir; siparişte iptal edilmemiş bilet kaldıysa ödeme Kısmi iade, hepsi iptal edildiyse İade edildi olur. Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/checkout/{id}/pay, /tickets/{id}/cancel, /orders · TicketController + OrderController`
- Test dosyası: `src/test/java/com/eventify/integration/OrderFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin yaklaşan 300 TL'lik "Hamlet" etkinliği ve %25 indirimli, 10 kullanım hakkı olan "KIS25" kuponu vardır. `hold(müşteri, koltuklar...)` koltukları `POST /events/{id}/hold` ile ayırır.

## Senaryo

- **Given** müşteri A1 ve A2 koltuklarını ayırmış
- **When** `POST /checkout/{id}/pay` `couponCode=kis25` ile gönderilir
- **Then**
  - `302 /tickets` ve "₺150 indirim" geçen başarı mesajı döner
  - 1 sipariş ve tutarı 450, durumu `COMPLETED` olan bir ödeme oluşur
  - kuponun kullanım sayısı 1 olur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Müşteri kuponla öder, indirimli sipariş ve ödeme kaydı oluşur, Siparişlerim sayfasında görünür")` ve `@Tag("F-22")` `@Tag("F-23")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`OrderFlowIT` sınıfına eklenecek tek bir `customer_paysWithCoupon` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrderFlowIT#customer_paysWithCoupon'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
