---
description: "F-22, F-23, F-14 · Müşteri yanlış kuponda hata görür, doğru kuponla öder, Siparişlerim'de indirimi ve iadeyi görür"
---

# OrderJourneyE2E · customer_paysWithCoupon_thenSeesOrderAndRefund

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`OrderJourneyE2E` sınıfına `customer_paysWithCoupon_thenSeesOrderAndRefund` adlı test metodunu yaz. Test şunu doğrular: **Müşteri yanlış kuponda hata görür, doğru kuponla öder, Siparişlerim'de indirimi ve iadeyi görür**

## Bağlam

- **F-22 · Kuponla ödeme:** Müşteri ödeme sayfasında kupon kodu yazabilir, kod büyük küçük harf ayırmaz. Kupon her bilet fiyatından yüzde indirim yapar, indirim her bilette tam liraya aşağı yuvarlanır. Olmayan, kapalı, süresi dolmuş, kullanım hakkı bitmiş kupon veya ücretsiz siparişte kupon reddedilir; ödeme yapılmaz, koltuklar ayrılmış kalır. Kupon son geçerlilik günü boyunca kullanılabilir. Başarılı ödemede kuponun kullanım sayısı 1 artar.
- **F-23 · Sipariş ve ödeme kaydı:** Her başarılı ödeme bir sipariş (biletler, ara toplam, indirim, ödenen tutar) ve tekil `PAY-` referanslı bir ödeme kaydı oluşturur. Ödenen tutar 0 ise ödeme yöntemi Ücretsiz, değilse Kart olur. Bilet iptal edilince o biletin indirimli tutarı iade edilir; siparişte iptal edilmemiş bilet kaldıysa ödeme Kısmi iade, hepsi iptal edildiyse İade edildi olur. Müşteri Siparişlerim sayfasında yalnızca kendi siparişlerini görür.
- **F-14 · Biletlerim ve iptal:** Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Ödeme sayfasında kupon, Siparişlerim ve iade`
- Test dosyası: `src/test/java/com/eventify/e2e/OrderJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** 400 TL'lik yaklaşan bir etkinlik, müşteri Can ve %25 indirimli "KIS25" kuponu
- **When** Can A1 ve A2 koltuklarını ayırır, önce "YANLIS" sonra "kis25" koduyla öder, Siparişlerim'i açar, Biletlerim'den bir bileti iptal eder, Siparişlerim'e döner
- **Then**
  - yanlış kodda "Kupon kodu geçersiz." görünür
  - doğru kodda "₺200 indirim" mesajı görünür
  - siparişte toplam "₺600", indirimde "KIS25", ödeme "Ödendi" görünür
  - iptalde "₺300 iade" görünür ve ödeme "Kısmi iade" olur

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Müşteri yanlış kuponda hata görür, doğru kuponla öder, Siparişlerim'de indirimi ve iadeyi görür")` ve `@Tag("F-22")` `@Tag("F-23")` `@Tag("F-14")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`OrderJourneyE2E` sınıfına eklenecek tek bir `customer_paysWithCoupon_thenSeesOrderAndRefund` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrderJourneyE2E#customer_paysWithCoupon_thenSeesOrderAndRefund'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
