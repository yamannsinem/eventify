---
description: "F-21 · Aynı kod veya sınır dışı indirim oranıyla kupon oluşturulamaz, form hatayla tekrar gösterilir"
---

# AdminCouponAuditIT · invalidCoupon_showsFormErrors

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AdminCouponAuditIT` sınıfına `invalidCoupon_showsFormErrors` adlı test metodunu yaz. Test şunu doğrular: **Aynı kod veya sınır dışı indirim oranıyla kupon oluşturulamaz, form hatayla tekrar gösterilir**

## Bağlam

- **F-21 · Kupon yönetimi:** Admin kupon oluşturur: kod 4-20 harf veya rakamdır ve büyük harfe çevrilerek saklanır, indirim %1-90, kullanım hakkı 1-1000 arasındadır, son geçerlilik tarihi bugünden önce olamaz. Aynı kod ikinci kez oluşturulamaz. Admin kuponu kapatıp yeniden açabilir.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/admin/coupons, /admin/logs · AdminCouponController + AdminAuditController`
- Test dosyası: `src/test/java/com/eventify/integration/AdminCouponAuditIT.java`
- Sınıftaki hazırlık: H2 üzerinde admin `admin@eventify.local` ve müşteri Ali (`ali@eventify.local`) vardır. Her testten sonra kupon ve işlem kayıtları temizlenir.

## Senaryo

- **Given** "KIS25" kuponu zaten var
- **When** önce "KIS25" koduyla, sonra sınır dışı indirim oranıyla kupon oluşturulmak istenir
- **Then**
  - sayfada "Bu kupon kodu zaten var" ve "İndirim oranı %1 ile %90 arasında olmalı" hataları görünür
  - kupon sayısı 1 olarak kalır

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Aynı kod veya sınır dışı indirim oranıyla kupon oluşturulamaz, form hatayla tekrar gösterilir")` ve `@Tag("F-21")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AdminCouponAuditIT` sınıfına eklenecek tek bir `invalidCoupon_showsFormErrors` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminCouponAuditIT#invalidCoupon_showsFormErrors'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
