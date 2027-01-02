---
description: "F-03 · F-03: Hatalı profil formu sayfada kalır, başka hesabın e-postası reddedilir, e-posta değişince yeniden giriş istenir"
---

# AccountFlowIT · updateProfile_errors_andEmailChangeLogsOut

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AccountFlowIT` sınıfına `updateProfile_errors_andEmailChangeLogsOut` adlı test metodunu yaz. Test şunu doğrular: **F-03: Hatalı profil formu sayfada kalır, başka hesabın e-postası reddedilir, e-posta değişince yeniden giriş istenir**

## Bağlam

- **F-03 · Profil güncelleme:** Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/me/profile, /me/password, /me/avatar · AccountController + AccountService + AvatarService`
- Test dosyası: `src/test/java/com/eventify/integration/AccountFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Eski1234" şifresiyle kayıtlıdır.

## Senaryo

- **Given** Ayşe giriş yapmış, Ali Demir (`ali@mail.com`) de kayıtlı
- **When** profil önce boş adla, sonra Ali'nin e-postasıyla, en son yeni bir e-postayla gönderilir
- **Then**
  - boş adda `200` ve "Ad soyad boş bırakılamaz"
  - Ali'nin e-postasında `200` ve "Bu e-posta adresi başka bir hesapta kullanılıyor"
  - yeni e-postada `302 /login?emailChanged` ve kullanıcı yeni e-postayla bulunur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("F-03: Hatalı profil formu sayfada kalır, başka hesabın e-postası reddedilir, e-posta değişince yeniden giriş istenir")` ve `@Tag("F-03")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AccountFlowIT` sınıfına eklenecek tek bir `updateProfile_errors_andEmailChangeLogsOut` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AccountFlowIT#updateProfile_errors_andEmailChangeLogsOut'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
