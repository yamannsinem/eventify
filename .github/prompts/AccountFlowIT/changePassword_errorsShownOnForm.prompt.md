---
description: "F-04 · F-04: Yanlış mevcut şifre, eşleşmeyen tekrar, aynı şifre ve kısa şifre formda hata olarak gösterilir"
---

# AccountFlowIT · changePassword_errorsShownOnForm

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AccountFlowIT` sınıfına `changePassword_errorsShownOnForm` adlı parametreli test metodunu yaz. Test şunu doğrular: **F-04: Yanlış mevcut şifre, eşleşmeyen tekrar, aynı şifre ve kısa şifre formda hata olarak gösterilir**

## Bağlam

- **F-04 · Şifre değiştirme:** Mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olmamalı ve tekrarıyla eşleşmeli.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/me/profile, /me/password, /me/avatar · AccountController + AccountService + AvatarService`
- Test dosyası: `src/test/java/com/eventify/integration/AccountFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Eski1234" şifresiyle kayıtlıdır.

## Senaryo

- **Given** Ayşe giriş yapmış, şifresi "Eski1234"; satırlar: yanlış mevcut şifre, eşleşmeyen tekrar, eskisiyle aynı şifre ve 4 karakterlik şifre
- **When** her satırdaki değerlerle `POST /me/password` gönderilir
- **Then**
  - sayfa `200` döner ve satırdaki hata mesajını gösterir
  - şifre hâlâ "Eski1234" ile eşleşir

## Test verisi

```java
@CsvSource({
        "Yanlis99, Yeni5678, Yeni5678, Mevcut şifren hatalı",
        "Eski1234, Yeni5678, Yeni9999, Yeni şifreler eşleşmiyor",
        "Eski1234, Eski1234, Eski1234, Yeni şifre eskisiyle aynı olamaz",
        "Eski1234, kisa, kisa, 8 ile 64 karakter"
})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("F-04: Yanlış mevcut şifre, eşleşmeyen tekrar, aynı şifre ve kısa şifre formda hata olarak gösterilir")` ve `@Tag("F-04")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AccountFlowIT` sınıfına eklenecek tek bir `changePassword_errorsShownOnForm` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AccountFlowIT#changePassword_errorsShownOnForm'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
