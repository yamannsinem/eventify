---
description: "F-02 · F-02: Doğru şifreyle giriş yapılır ve ana sayfaya dönülür"
---

# AuthFlowIT · login_correctPassword

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AuthFlowIT` sınıfına `login_correctPassword` adlı test metodunu yaz. Test şunu doğrular: **F-02: Doğru şifreyle giriş yapılır ve ana sayfaya dönülür**

## Bağlam

- **F-02 · Giriş ve çıkış:** E-posta ve şifreyle giriş yapılır. Yanlış şifrede hata gösterilir. Kilitli hesap giriş yapamaz.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/register, /login · AuthController + Spring Security form girişi`
- Test dosyası: `src/test/java/com/eventify/integration/AuthFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Sifre1234" şifresiyle (BCrypt) kayıtlıdır.

## Senaryo

- **Given** Ayşe kayıtlı
- **When** `formLogin("/login")` e-posta alanıyla doğru şifreyle gönderilir
- **Then**
  - `302 /` döner
  - kullanıcı `USER` rolüyle oturum açmış olur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("F-02: Doğru şifreyle giriş yapılır ve ana sayfaya dönülür")` ve `@Tag("F-02")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AuthFlowIT` sınıfına eklenecek tek bir `login_correctPassword` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AuthFlowIT#login_correctPassword'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
