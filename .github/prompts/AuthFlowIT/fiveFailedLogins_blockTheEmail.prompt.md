---
description: "G-06 · Aynı e-postayla 5 hatalı girişten sonra doğru şifre de 15 dakika kabul edilmez"
---

# AuthFlowIT · fiveFailedLogins_blockTheEmail

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AuthFlowIT` sınıfına `fiveFailedLogins_blockTheEmail` adlı test metodunu yaz. Test şunu doğrular: **Aynı e-postayla 5 hatalı girişten sonra doğru şifre de 15 dakika kabul edilmez**

## Bağlam

- **G-06 · Güvenlik:** Aynı e-postayla üst üste 5 hatalı giriş yapılırsa o e-postayla 15 dakika giriş yapılamaz (`302 /login?blocked`), doğru şifre de kabul edilmez. Başarılı giriş hatalı deneme sayısını sıfırlar.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/register, /login · AuthController + Spring Security form girişi`
- Test dosyası: `src/test/java/com/eventify/integration/AuthFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Sifre1234" şifresiyle (BCrypt) kayıtlıdır.

## Senaryo

- **Given** `deneme@mail.com` ve `ayse@mail.com` hesapları `Sifre1234` şifresiyle kayıtlı
- **When** `deneme@mail.com` ile 5 kez yanlış şifreyle, sonra doğru şifreyle giriş denenir; ardından `ayse@mail.com` doğru şifreyle giriş yapar
- **Then**
  - 5 yanlış deneme `302 /login?error` döner
  - 6. denemede doğru şifre de `302 /login?blocked` döner ve kullanıcı giriş yapmamış olur
  - başka e-posta engellenmez, Ayşe giriş yapar

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Aynı e-postayla 5 hatalı girişten sonra doğru şifre de 15 dakika kabul edilmez")` ve `@Tag("G-06")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AuthFlowIT` sınıfına eklenecek tek bir `fiveFailedLogins_blockTheEmail` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AuthFlowIT#fiveFailedLogins_blockTheEmail'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
