---
description: "F-21, F-25 · Admin kupon oluşturur, kod büyük harfle kaydedilir ve işlem kaydında görünür"
---

# AdminCouponAuditIT · admin_createsCoupon

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AdminCouponAuditIT` sınıfına `admin_createsCoupon` adlı test metodunu yaz. Test şunu doğrular: **Admin kupon oluşturur, kod büyük harfle kaydedilir ve işlem kaydında görünür**

## Bağlam

- **F-21 · Kupon yönetimi:** Admin kupon oluşturur: kod 4-20 harf veya rakamdır ve büyük harfe çevrilerek saklanır, indirim %1-90, kullanım hakkı 1-1000 arasındadır, son geçerlilik tarihi bugünden önce olamaz. Aynı kod ikinci kez oluşturulamaz. Admin kuponu kapatıp yeniden açabilir.
- **F-25 · İşlem kaydı:** Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/admin/coupons, /admin/logs · AdminCouponController + AdminAuditController`
- Test dosyası: `src/test/java/com/eventify/integration/AdminCouponAuditIT.java`
- Sınıftaki hazırlık: H2 üzerinde admin `admin@eventify.local` ve müşteri Ali (`ali@eventify.local`) vardır. Her testten sonra kupon ve işlem kayıtları temizlenir.

## Senaryo

- **Given** admin giriş yapmış
- **When** `POST /admin/coupons` kod "yilbasi30", %30, 100 kullanım ve ileri bir tarihle gönderilir
- **Then**
  - `302 /admin/coupons` döner ve "YILBASI30" kaydedilir
  - kupon sayfasında "YILBASI30" ve "Geçerli" görünür
  - işlem kaydında "Kupon oluşturuldu" ve "YILBASI30 · %30 · 100 kullanım" görünür

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Admin kupon oluşturur, kod büyük harfle kaydedilir ve işlem kaydında görünür")` ve `@Tag("F-21")` `@Tag("F-25")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AdminCouponAuditIT` sınıfına eklenecek tek bir `admin_createsCoupon` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminCouponAuditIT#admin_createsCoupon'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
