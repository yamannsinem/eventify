---
description: "Gereksinim dışı · Kullanıcı menüsündeki panel linkleri role göre değişir"
---

# NavigationMenuIT · userMenu_showsLinksByRole

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`NavigationMenuIT` sınıfına `userMenu_showsLinksByRole` adlı parametreli test metodunu yaz. Test şunu doğrular: **Kullanıcı menüsündeki panel linkleri role göre değişir**

## Bağlam

- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/09-ui-pages.md](../../../docs/prompts/09-ui-pages.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `fragments/layout.html · NavigationAdvice`
- Test dosyası: `src/test/java/com/eventify/integration/NavigationMenuIT.java`
- Sınıftaki hazırlık: Veri kurulmaz; yalnızca ana sayfanın HTML çıktısı incelenir.

## Senaryo

- **Given** parametredeki rolle giriş yapılmış
- **When** ana sayfa açılır
- **Then**
  - `user-menu` vardır
  - `menu-admin` yalnızca admin, `menu-organizer` yalnızca organizatör için vardır

## Test verisi

```java
@CsvSource({
        "ADMIN, true, false",
        "ORGANIZER, false, true",
        "USER, false, false"
})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Kullanıcı menüsündeki panel linkleri role göre değişir")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`NavigationMenuIT` sınıfına eklenecek tek bir `userMenu_showsLinksByRole` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=NavigationMenuIT#userMenu_showsLinksByRole'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
