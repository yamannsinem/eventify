---
description: "F-04 · F-04: Mevcut şifre yanlışsa hata gösterilir, şifre değişmez"
---

# AccountFlowIT · changePassword_wrongCurrentPassword

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AccountFlowIT` sınıfına `changePassword_wrongCurrentPassword` adlı test metodunu yaz. Test şunu doğrular: **F-04: Mevcut şifre yanlışsa hata gösterilir, şifre değişmez**

## Bağlam

- **F-04 · Şifre değiştirme:** Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/me/profile, /me/password · AccountController + AccountService`
- Test dosyası: `src/test/java/com/eventify/integration/AccountFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Eski1234" şifresiyle kayıtlıdır.

## Senaryo

- **Given** Ayşe giriş yapmış
- **When** mevcut şifre yanlış girilerek `POST /me/password` gönderilir
- **Then**
  - `passwordForm` modelinde `currentPassword` alan hatası olur
  - özet hâlâ "Eski1234" ile eşleşir

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("F-04: Mevcut şifre yanlışsa hata gösterilir, şifre değişmez")` ve `@Tag("F-04")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AccountFlowIT` sınıfına eklenecek tek bir `changePassword_wrongCurrentPassword` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AccountFlowIT#changePassword_wrongCurrentPassword'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
