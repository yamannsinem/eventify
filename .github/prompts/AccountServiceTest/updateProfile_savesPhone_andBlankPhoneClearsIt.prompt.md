---
description: "F-22, F-03 · Telefon boşlukları silinerek kaydedilir, boş bırakılırsa silinir; e-posta değişmezse oturum kapanmaz"
---

# AccountServiceTest · updateProfile_savesPhone_andBlankPhoneClearsIt

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AccountServiceTest` sınıfına `updateProfile_savesPhone_andBlankPhoneClearsIt` adlı test metodunu yaz. Test şunu doğrular: **Telefon boşlukları silinerek kaydedilir, boş bırakılırsa silinir; e-posta değişmezse oturum kapanmaz**

## Bağlam

- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- **F-03 · Profil güncelleme:** Ad soyad ve e-posta değiştirilebilir. E-posta değişirse yeniden giriş gerekir.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.AccountService`
- Test dosyası: `src/test/java/com/eventify/unit/AccountServiceTest.java`
- Sınıftaki hazırlık: `UserRepository` ve `PasswordEncoder` taklit edilir, servis `@InjectMocks` ile kurulur. `ayse@mail.com` adresli "Ayşe Yılmaz" kullanıcısı (şifre özeti `ESKI_HASH`) depodan döner.

## Senaryo

- **Given** Ayşe'nin telefonu yok
- **When** Ayşe ad soyadı " Ayşe Kaya ", e-postası aynı adresin büyük harflisi ve telefonu " 0555 123 45 67 " olarak profilini günceller; sonra telefonu yalnızca boşluk olarak gönderir
- **Then**
  - e-posta değişmediği için `false` döner
  - ad soyad "Ayşe Kaya", telefon "0555 123 45 67" olarak kırpılıp kaydedilir
  - ikinci güncellemede telefon `null` olur
  - kullanıcı iki kez kaydedilir

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Telefon boşlukları silinerek kaydedilir, boş bırakılırsa silinir; e-posta değişmezse oturum kapanmaz")` ve `@Tag("F-22")` `@Tag("F-03")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AccountServiceTest` sınıfına eklenecek tek bir `updateProfile_savesPhone_andBlankPhoneClearsIt` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AccountServiceTest#updateProfile_savesPhone_andBlankPhoneClearsIt` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
