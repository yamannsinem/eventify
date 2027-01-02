---
description: "F-03 · F-03: Ad soyad güncellenir ve veritabanına yazılır"
---

# AccountFlowIT · updateProfile_changesName

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AccountFlowIT` sınıfına `updateProfile_changesName` adlı test metodunu yaz. Test şunu doğrular: **F-03: Ad soyad güncellenir ve veritabanına yazılır**

## Bağlam

- **F-03 · Profil güncelleme:** Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/me/profile, /me/password, /me/avatar · AccountController + AccountService + AvatarService`
- Test dosyası: `src/test/java/com/eventify/integration/AccountFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Eski1234" şifresiyle kayıtlıdır.

## Senaryo

- **Given** Ayşe müşteri olarak giriş yapmış
- **When** `POST /me/profile` ad "Ayşe Kaya" ve aynı e-postayla CSRF anahtarıyla gönderilir
- **Then**
  - `302 /me/profile` döner
  - veritabanındaki ad "Ayşe Kaya" olur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("F-03: Ad soyad güncellenir ve veritabanına yazılır")` ve `@Tag("F-03")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AccountFlowIT` sınıfına eklenecek tek bir `updateProfile_changesName` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AccountFlowIT#updateProfile_changesName'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
