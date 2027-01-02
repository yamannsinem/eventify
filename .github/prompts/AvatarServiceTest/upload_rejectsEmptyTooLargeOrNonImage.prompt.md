---
description: "F-22 · Boş, 2 MB'tan büyük ya da resim olmayan dosya (SVG dahil) kaydedilmez"
---

# AvatarServiceTest · upload_rejectsEmptyTooLargeOrNonImage

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AvatarServiceTest` sınıfına `upload_rejectsEmptyTooLargeOrNonImage` adlı test metodunu yaz. Test şunu doğrular: **Boş, 2 MB'tan büyük ya da resim olmayan dosya (SVG dahil) kaydedilmez**

## Bağlam

- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.AvatarService`
- Test dosyası: `src/test/java/com/eventify/unit/AvatarServiceTest.java`
- Sınıftaki hazırlık: `UserAvatarRepository` ve `UserRepository` taklit edilir. Saat 2 Ocak 2027 12:00 (İstanbul) olarak sabittir. `ayse@mail.com` adresli, id'si 4 olan "Ayşe Yılmaz" müşterisi depodan döner; `save` kendisine verilen kaydı geri döndürür.

## Senaryo

- **Given** boş dosya, JPEG başlıklı ama 2 MB'tan 1 bayt büyük dosya ve içinde betik olan bir SVG dosyası
- **When** Ayşe her birini `upload` ile yükler
- **Then**
  - boş dosyada "Yüklemek için bir fotoğraf seç." mesajlı `AvatarException` fırlatılır
  - büyük dosyada "Fotoğraf en fazla 2 MB olabilir." mesajlı `AvatarException` fırlatılır
  - SVG reddedilir ve `detectType` `null` döner
  - hiçbir kayıt yapılmaz

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Boş, 2 MB'tan büyük ya da resim olmayan dosya (SVG dahil) kaydedilmez")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AvatarServiceTest` sınıfına eklenecek tek bir `upload_rejectsEmptyTooLargeOrNonImage` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AvatarServiceTest#upload_rejectsEmptyTooLargeOrNonImage` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
