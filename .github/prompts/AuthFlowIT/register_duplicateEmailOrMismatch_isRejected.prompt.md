---
description: "F-01 · Kayıtlı e-postayla ya da eşleşmeyen şifre tekrarıyla kayıt yapılmaz, hata formda gösterilir"
---

# AuthFlowIT · register_duplicateEmailOrMismatch_isRejected

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AuthFlowIT` sınıfına `register_duplicateEmailOrMismatch_isRejected` adlı parametreli test metodunu yaz. Test şunu doğrular: **Kayıtlı e-postayla ya da eşleşmeyen şifre tekrarıyla kayıt yapılmaz, hata formda gösterilir**

## Bağlam

- **F-01 · Kayıt olma:** Ad soyad, e-posta, 8-64 karakter şifre ve şifre tekrarı istenir. Aynı e-posta ikinci kez kullanılamaz. KVKK aydınlatma metninin okunduğu onaylanmadan kayıt yapılmaz. Yeni hesap müşteri rolüyle açılır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/register, /login · AuthController + Spring Security form girişi`
- Test dosyası: `src/test/java/com/eventify/integration/AuthFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde `ayse@mail.com` adresli "Ayşe Yılmaz" müşterisi "Sifre1234" şifresiyle (BCrypt) kayıtlıdır.

## Senaryo

- **Given** Ayşe (`ayse@mail.com`) kayıtlı; satırlar: aynı e-posta, aynı e-postanın büyük harflisi ve yeni e-postayla eşleşmeyen şifre tekrarı
- **When** KVKK onayıyla `POST /register` gönderilir
- **Then**
  - sayfa `200` döner ve satırdaki hata ("Bu e-posta adresi zaten kullanılıyor" ya da "Şifreler eşleşmiyor") görünür
  - kullanıcı sayısı 1 kalır

## Test verisi

```java
@CsvSource({
        "ayse@mail.com, Sifre1234, Bu e-posta adresi zaten kullanılıyor",
        "AYSE@MAIL.COM, Sifre1234, Bu e-posta adresi zaten kullanılıyor",
        "yeni@mail.com, Sifre9999, Şifreler eşleşmiyor"
})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Kayıtlı e-postayla ya da eşleşmeyen şifre tekrarıyla kayıt yapılmaz, hata formda gösterilir")` ve `@Tag("F-01")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AuthFlowIT` sınıfına eklenecek tek bir `register_duplicateEmailOrMismatch_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AuthFlowIT#register_duplicateEmailOrMismatch_isRejected'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
