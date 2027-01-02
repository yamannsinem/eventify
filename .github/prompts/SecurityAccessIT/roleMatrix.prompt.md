---
description: "G-02 · Rol bazlı yetki matrisi: her sayfa giriş yapmamış kişi, müşteri, organizatör ve admin için (src/test/resources/yetki-matrisi.csv)"
---

# SecurityAccessIT · roleMatrix

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`SecurityAccessIT` sınıfına `roleMatrix` adlı parametreli test metodunu yaz. Test şunu doğrular: **Rol bazlı yetki matrisi: her sayfa giriş yapmamış kişi, müşteri, organizatör ve admin için (src/test/resources/yetki-matrisi.csv)**

## Bağlam

- **G-02 · Güvenlik:** Rol yetkisi olmayan sayfa 403 döner, giriş yapmamış kişi giriş sayfasına yönlendirilir.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `SecurityConfig · adres yetkileri ve CSRF koruması`
- Test dosyası: `src/test/java/com/eventify/integration/SecurityAccessIT.java`
- Sınıftaki hazırlık: H2 üzerinde `test@eventify.local` kullanıcısı kayıtlıdır; rol her istekte `with(user(...).roles(...))` ile verilir, `ANONIM` satırlarında kullanıcı verilmez.

## Senaryo

- **Given** `yetki-matrisi.csv` dosyasındaki her satır: rol (`ANONIM`, `USER`, `ORGANIZER`, `ADMIN`), adres, beklenen durum; 30 sayfa x 4 rol = 120 satır
- **When** adres `GET` ile istenir; `ANONIM` satırında giriş yapılmaz, diğerlerinde o rolle giriş yapılmış olur
- **Then**
  - dönen durum kodu satırdaki beklenen durumla aynıdır
  - herkese açık sayfalar her rolde `200`, korumalı sayfalar ziyaretçiye `302`, yetkisi olmayan role `403` döner

## Test verisi

```java
@CsvFileSource(resources = "/yetki-matrisi.csv", numLinesToSkip = 1)
```

`src/test/resources/yetki-matrisi.csv` dosyasında 120 satır vardır, ilk satırlar:

```csv
rol,adres,beklenenDurum
ANONIM,/,200
USER,/,200
ORGANIZER,/,200
ADMIN,/,200
ANONIM,/login,200
USER,/login,200
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Rol bazlı yetki matrisi: her sayfa giriş yapmamış kişi, müşteri, organizatör ve admin için (src/test/resources/yetki-matrisi.csv)")` ve `@Tag("G-02")` ekle.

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
