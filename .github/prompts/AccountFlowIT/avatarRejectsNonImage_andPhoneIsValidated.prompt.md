---
description: "F-22 · Resim olmayan dosya reddedilir; telefon biçimi doğrulanır, kaydedilir ve organizatör başvurusunda hazır gelir"
---

# AccountFlowIT · avatarRejectsNonImage_andPhoneIsValidated

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AccountFlowIT` sınıfına `avatarRejectsNonImage_andPhoneIsValidated` adlı test metodunu yaz. Test şunu doğrular: **Resim olmayan dosya reddedilir; telefon biçimi doğrulanır, kaydedilir ve organizatör başvurusunda hazır gelir**

## Bağlam

- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/me/profile, /me/password, /me/avatar · AccountController + AccountService + AvatarService`
- Test dosyası: `src/test/java/com/eventify/integration/AccountFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Eski1234" şifresiyle kayıtlıdır.

## Senaryo

- **Given** Ayşe giriş yapmış
- **When** adı `ben.png` olan ama içi SVG olan dosya yüklenir; profil önce "12345", sonra "0555 123 45 67" telefonuyla gönderilir; organizatör başvuru sayfası açılır
- **Then**
  - SVG "Yalnızca JPG, PNG ya da WebP fotoğraf yükleyebilirsin." hatasıyla reddedilir, fotoğraf `404` kalır
  - hatalı telefonda sayfa `200` ve "Telefonu 05xx xxx xx xx biçiminde yaz" gösterir
  - doğru telefon kaydedilir
  - başvuru formunda telefon hazır gelir

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Resim olmayan dosya reddedilir; telefon biçimi doğrulanır, kaydedilir ve organizatör başvurusunda hazır gelir")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AccountFlowIT` sınıfına eklenecek tek bir `avatarRejectsNonImage_andPhoneIsValidated` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AccountFlowIT#avatarRejectsNonImage_andPhoneIsValidated'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
