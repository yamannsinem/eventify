---
description: "G-02 · Giriş yapmayan kullanıcı login sayfasına yönlendirilir"
---

# SecurityAccessIT · protectedPages_redirectAnonymousToLogin

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`SecurityAccessIT` sınıfına `protectedPages_redirectAnonymousToLogin` adlı parametreli test metodunu yaz. Test şunu doğrular: **Giriş yapmayan kullanıcı login sayfasına yönlendirilir**

## Bağlam

- **G-02 · Güvenlik:** Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `SecurityConfig · adres yetkileri ve CSRF koruması`
- Test dosyası: `src/test/java/com/eventify/integration/SecurityAccessIT.java`
- Sınıftaki hazırlık: H2 üzerinde `test@eventify.local` kullanıcısı kayıtlıdır; rol her istekte `with(user(...).roles(...))` ile verilir, `ANONIM` satırlarında kullanıcı verilmez.

## Senaryo

- **Given** giriş yapılmamış; adres parametredeki korumalı sayfa
- **When** adres `GET` ile istenir
- **Then**
  - 3xx yönlendirme döner
  - yönlendirme giriş sayfasına (`**/login`) gider

## Test verisi

```java
@ValueSource(strings = {"/admin", "/organizer", "/me", "/me/profile", "/tickets"})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Giriş yapmayan kullanıcı login sayfasına yönlendirilir")` ve `@Tag("G-02")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`SecurityAccessIT` sınıfına eklenecek tek bir `protectedPages_redirectAnonymousToLogin` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=SecurityAccessIT#protectedPages_redirectAnonymousToLogin'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
