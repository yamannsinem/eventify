---
description: "F-23, G-04 · Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür"
---

# OrderFlowIT · ordersPage_showsOnlyOwnOrders

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`OrderFlowIT` sınıfına `ordersPage_showsOnlyOwnOrders` adlı test metodunu yaz. Test şunu doğrular: **Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür**

## Bağlam

- **F-23 · Sipariş ve ödeme kaydı:** Her başarılı ödeme bir sipariş (biletler, ara toplam, indirim, ödenen tutar) ve tekil `PAY-` referanslı bir ödeme kaydı oluşturur. Ödenen tutar 0 ise ödeme yöntemi Ücretsiz, değilse Kart olur. Bilet iptal edilince o biletin indirimli tutarı iade edilir; siparişte iptal edilmemiş bilet kaldıysa ödeme Kısmi iade, hepsi iptal edildiyse İade edildi olur. Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür.
- **G-04 · Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.:** Kullanıcı başkasına ait bilet, etkinlik, bildirim veya yorum üzerinde işlem yapamaz (403), başkasının siparişlerini göremez.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/checkout/{id}/pay, /tickets/{id}/cancel, /orders · TicketController + OrderController`
- Test dosyası: `src/test/java/com/eventify/integration/OrderFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin yaklaşan 300 TL'lik "Hamlet" etkinliği ve %25 indirimli, 10 kullanım hakkı olan "KIS25" kuponu vardır. `hold(müşteri, koltuklar...)` koltukları `POST /events/{id}/hold` ile ayırır.

## Senaryo

- **Given** birinci müşteri D1 koltuğunu ödemiş
- **When** ikinci müşteri `GET /orders` açar
- **Then**
  - sayfada birinci müşterinin `PAY-` referansı görünmez
  - "Henüz siparişin yok" görünür

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür")` ve `@Tag("F-23")` `@Tag("G-04")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`OrderFlowIT` sınıfına eklenecek tek bir `ordersPage_showsOnlyOwnOrders` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrderFlowIT#ordersPage_showsOnlyOwnOrders'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
