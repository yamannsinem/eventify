---
description: "F-25 · Kullanıcı kilitleme kayda geçer, işlem türüne göre süzülebilir, tanımsız tür 400 döner"
---

# AdminCouponAuditIT · auditLog_filtersByAction

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AdminCouponAuditIT` sınıfına `auditLog_filtersByAction` adlı test metodunu yaz. Test şunu doğrular: **Kullanıcı kilitleme kayda geçer, işlem türüne göre süzülebilir, tanımsız tür 400 döner**

## Bağlam

- **F-25 · İşlem kaydı:** Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez.
- Modül belgesi: [docs/modules/order-payment.md](../../../docs/modules/order-payment.md)
- Geliştirme prompt'u: [docs/prompts/08-order-payment.md](../../../docs/prompts/08-order-payment.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/admin/coupons, /admin/logs · AdminCouponController + AdminAuditController`
- Test dosyası: `src/test/java/com/eventify/integration/AdminCouponAuditIT.java`
- Sınıftaki hazırlık: H2 üzerinde admin `admin@eventify.local` ve müşteri Ali (`ali@eventify.local`) vardır. Her testten sonra kupon ve işlem kayıtları temizlenir.

## Senaryo

- **Given** admin Ali'yi kilitlemiş ve "SUZGEC10" kuponunu oluşturmuş
- **When** `GET /admin/logs?action=USER_LOCKED`, sonra `?action=YOK` istenir
- **Then**
  - süzgeçte "ali@eventify.local" görünür, "SUZGEC10" görünmez
  - tanımsız tür `400` döner

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Kullanıcı kilitleme kayda geçer, işlem türüne göre süzülebilir, tanımsız tür 400 döner")` ve `@Tag("F-25")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AdminCouponAuditIT` sınıfına eklenecek tek bir `auditLog_filtersByAction` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminCouponAuditIT#auditLog_filtersByAction'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
