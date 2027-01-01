---
description: "F-01, G-01 · F-01: Başarılı kayıt sonrası login sayfasına yönlendirilir, şifre hash'li saklanır"
---

# AuthFlowIT · register_success

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AuthFlowIT` sınıfına `register_success` adlı test metodunu yaz. Test şunu doğrular: **F-01: Başarılı kayıt sonrası login sayfasına yönlendirilir, şifre hash'li saklanır**

## Bağlam

- **F-01 · Kayıt olma:** Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. Yeni hesap müşteri rolüyle açılır.
- **G-01 · Şifreler BCrypt ile saklanır.:** Şifreler BCrypt ile saklanır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/register, /login · AuthController + Spring Security form girişi`
- Test dosyası: `src/test/java/com/eventify/integration/AuthFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Sifre1234" şifresiyle (BCrypt) kayıtlıdır.

## Senaryo

- **Given** `mehmet@mail.com` kayıtlı değil
- **When** `POST /register` geçerli alanlarla ve "Sifre1234" şifresiyle gönderilir
- **Then**
  - `302 /login?registered` döner
  - kaydedilen özet "Sifre1234" ile eşleşir (düz metin saklanmaz)

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("F-01: Başarılı kayıt sonrası login sayfasına yönlendirilir, şifre hash'li saklanır")` ve `@Tag("F-01")` `@Tag("G-01")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AuthFlowIT` sınıfına eklenecek tek bir `register_success` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AuthFlowIT#register_success'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
