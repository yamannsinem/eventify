---
description: "G-03 · CSRF anahtarı olmadan gönderilen form 403 ile reddedilir, giriş yapmamış kişi de Türkçe 403 sayfasını görür, anahtarla gönderilen kabul edilir"
---

# SecurityAccessIT · postWithoutCsrf_isForbidden

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`SecurityAccessIT` sınıfına `postWithoutCsrf_isForbidden` adlı test metodunu yaz. Test şunu doğrular: **CSRF anahtarı olmadan gönderilen form 403 ile reddedilir, giriş yapmamış kişi de Türkçe 403 sayfasını görür, anahtarla gönderilen kabul edilir**

## Bağlam

- **G-03 · Güvenlik:** Bütün POST formları CSRF anahtarı ister, anahtarsız istek 403 döner ve giriş yapmamış kişiye de Türkçe "Erişim engellendi" sayfası gösterilir.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `SecurityConfig · adres yetkileri ve CSRF koruması`
- Test dosyası: `src/test/java/com/eventify/integration/SecurityAccessIT.java`
- Sınıftaki hazırlık: H2 üzerinde `test@eventify.local` kullanıcısı kayıtlıdır; rol her istekte `with(user(...).roles(...))` ile verilir, `ANONIM` satırlarında kullanıcı verilmez.

## Senaryo

- **Given** iletişim formu ve şifre değiştirme formu için geçerli alanlar hazır
- **When** form önce giriş yapmamış kişi olarak, sonra giriş yapmış müşteri olarak CSRF anahtarı olmadan `POST` ile gönderilir; giriş yapmamış kişi `/403` sayfasını açar; en son iletişim formu `with(csrf())` ile gönderilir
- **Then**
  - anahtarsız iki istek de `403` döner, ilk istek `/403` sayfasına yönlenir
  - giriş yapmamış kişi `/403` sayfasında "Erişim engellendi" yazısını görür
  - anahtarla gönderilen iletişim formu kabul edilir ve yönlendirme (3xx) döner

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("CSRF anahtarı olmadan gönderilen form 403 ile reddedilir, giriş yapmamış kişi de Türkçe 403 sayfasını görür, anahtarla gönderilen kabul edilir")` ve `@Tag("G-03")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`SecurityAccessIT` sınıfına eklenecek tek bir `postWithoutCsrf_isForbidden` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=SecurityAccessIT#postWithoutCsrf_isForbidden'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
