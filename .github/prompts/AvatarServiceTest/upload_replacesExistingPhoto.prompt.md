---
description: "F-22 · Yeni fotoğraf eskisinin yerine yazılır, ikinci kayıt açılmaz"
---

# AvatarServiceTest · upload_replacesExistingPhoto

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AvatarServiceTest` sınıfına `upload_replacesExistingPhoto` adlı test metodunu yaz. Test şunu doğrular: **Yeni fotoğraf eskisinin yerine yazılır, ikinci kayıt açılmaz**

## Bağlam

- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.AvatarService`
- Test dosyası: `src/test/java/com/eventify/unit/AvatarServiceTest.java`
- Sınıftaki hazırlık: `UserAvatarRepository` ve `UserRepository` taklit edilir. Saat 2 Ocak 2027 12:00 (İstanbul) olarak sabittir. `ayse@mail.com` adresli, id'si 4 olan "Ayşe Yılmaz" müşterisi depodan döner; `save` kendisine verilen kaydı geri döndürür.

## Senaryo

- **Given** Ayşe'nin 3 gün önce yüklenmiş PNG fotoğrafı var
- **When** Ayşe 8 baytlık bir JPEG yükler
- **Then**
  - dönen kayıt eski kaydın kendisidir, ikinci kayıt açılmaz
  - türü `image/jpeg`, güncellenme zamanı sabit saat olur
  - veri yeni dosyanın 8 baytıdır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Yeni fotoğraf eskisinin yerine yazılır, ikinci kayıt açılmaz")` ve `@Tag("F-22")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AvatarServiceTest` sınıfına eklenecek tek bir `upload_replacesExistingPhoto` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AvatarServiceTest#upload_replacesExistingPhoto` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
