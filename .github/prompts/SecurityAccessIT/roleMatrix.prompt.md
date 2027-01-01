---
description: "G-02 · Rol bazlı yetki matrisi (src/test/resources/yetki-matrisi.csv)"
---

# SecurityAccessIT · roleMatrix

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`SecurityAccessIT` sınıfına `roleMatrix` adlı parametreli test metodunu yaz. Test şunu doğrular: **Rol bazlı yetki matrisi (src/test/resources/yetki-matrisi.csv)**

## Bağlam

- **G-02 · Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir.:** Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir.
- Modül belgesi: [docs/modules/role-management.md](../../../docs/modules/role-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `SecurityConfig · adres yetkileri`
- Test dosyası: `src/test/java/com/eventify/integration/SecurityAccessIT.java`
- Sınıftaki hazırlık: Veri kurulmaz; kullanıcılar `with(user(...).roles(...))` ile taklit edilir.

## Senaryo

- **Given** `yetki-matrisi.csv` dosyasındaki her satır: adres, rol, beklenen durum
- **When** o rolle giriş yapılmış kullanıcı adresi `GET` ile ister
- **Then**
  - dönen durum kodu satırdaki beklenen durumla aynıdır

## Test verisi

```java
@CsvFileSource(resources = "/yetki-matrisi.csv", numLinesToSkip = 1)
```

`src/test/resources/yetki-matrisi.csv` dosyasında 55 satır vardır, ilk satırlar:

```csv
rol,adres,beklenenDurum
ADMIN,/admin,200
ORGANIZER,/admin,403
USER,/admin,403
ADMIN,/admin/users,200
ORGANIZER,/admin/users,403
USER,/admin/users,403
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Rol bazlı yetki matrisi (src/test/resources/yetki-matrisi.csv)")` ve `@Tag("G-02")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`SecurityAccessIT` sınıfına eklenecek tek bir `roleMatrix` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=SecurityAccessIT#roleMatrix'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
