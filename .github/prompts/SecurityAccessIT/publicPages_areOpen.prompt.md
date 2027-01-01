---
description: "G-02 · Herkese açık sayfalar giriş yapmadan açılır"
---

# SecurityAccessIT · publicPages_areOpen

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`SecurityAccessIT` sınıfına `publicPages_areOpen` adlı parametreli test metodunu yaz. Test şunu doğrular: **Herkese açık sayfalar giriş yapmadan açılır**

## Bağlam

- **G-02 · Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir.:** Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir.
- Modül belgesi: [docs/modules/role-management.md](../../../docs/modules/role-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `SecurityConfig · adres yetkileri`
- Test dosyası: `src/test/java/com/eventify/integration/SecurityAccessIT.java`
- Sınıftaki hazırlık: Veri kurulmaz; kullanıcılar `with(user(...).roles(...))` ile taklit edilir.

## Senaryo

- **Given** giriş yapılmamış; adres parametredeki herkese açık sayfa
- **When** adres `GET` ile istenir
- **Then**
  - `200` döner

## Test verisi

```java
@ValueSource(strings = {"/", "/login", "/register", "/destek", "/iletisim", "/events"})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Herkese açık sayfalar giriş yapmadan açılır")` ve `@Tag("G-02")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`SecurityAccessIT` sınıfına eklenecek tek bir `publicPages_areOpen` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=SecurityAccessIT#publicPages_areOpen'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
