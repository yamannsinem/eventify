---
description: "F-22 · Fotoğrafın türü uzantıdan değil dosyanın ilk baytlarından anlaşılır"
---

# AvatarServiceTest · upload_detectsTypeFromContent

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AvatarServiceTest` sınıfına `upload_detectsTypeFromContent` adlı parametreli test metodunu yaz. Test şunu doğrular: **Fotoğrafın türü uzantıdan değil dosyanın ilk baytlarından anlaşılır**

## Bağlam

- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.AvatarService`
- Test dosyası: `src/test/java/com/eventify/unit/AvatarServiceTest.java`
- Sınıftaki hazırlık: `UserAvatarRepository` ve `UserRepository` taklit edilir. Saat 2 Ocak 2027 12:00 (İstanbul) olarak sabittir. `ayse@mail.com` adresli, id'si 4 olan "Ayşe Yılmaz" müşterisi depodan döner; `save` kendisine verilen kaydı geri döndürür.

## Senaryo

- **Given** parametredeki ilk baytlarla başlayan dosya: JPEG (`FFD8FF`), PNG (`89504E470D0A1A0A`) ve WebP (`RIFF....WEBP`)
- **When** Ayşe dosyayı `upload` ile yükler
- **Then**
  - kaydın türü parametredeki değer (`image/jpeg`, `image/png`, `image/webp`) olur
  - kayıt Ayşe'ye bağlanır
  - güncellenme zamanı sabit saat olur

## Test verisi

```java
@CsvSource({
        "ffd8ffe000104a464946, image/jpeg",
        "89504e470d0a1a0a0000, image/png",
        "524946461a00000057454250, image/webp"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Fotoğrafın türü uzantıdan değil dosyanın ilk baytlarından anlaşılır")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AvatarServiceTest` sınıfına eklenecek tek bir `upload_detectsTypeFromContent` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AvatarServiceTest#upload_detectsTypeFromContent` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
