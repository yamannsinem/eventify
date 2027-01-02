---
description: "F-22, AI · Kullanıcı bulunamadığında user metodu UserNotFoundException fırlatır"
---

# AvatarServiceAiTest · user_emailNotFound_throwsUserNotFoundException

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`AvatarServiceAiTest` sınıfına `user_emailNotFound_throwsUserNotFoundException` adlı test metodunu yaz. Test şunu doğrular: **Kullanıcı bulunamadığında user metodu UserNotFoundException fırlatır**

## Bağlam

- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)
- Test edilen: `com.eventify.user.AvatarService` (`src/main/java/com/eventify/user/AvatarService.java`)
- Kapsanmayan metotlar (JaCoCo):
  - detectType (satır 31): 1/9 satır, 2/10 dal çalışmadı
  - user (satır 87): 1/1 satır, 0/0 dal çalışmadı
- Test dosyası: `src/test/java/com/eventify/ai/generated/AvatarServiceAiTest.java`

## Senaryo

- **Given** Veritabanında kayıtlı olmayan e-posta adresi
- **When** user metodu çağrıldığında
- **Then**
  - UserNotFoundException hatası fırlatılmalıdır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Kullanıcı bulunamadığında user metodu UserNotFoundException fırlatır")` ve `@Tag("F-22")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`AvatarServiceAiTest` sınıfında tek bir `user_emailNotFound_throwsUserNotFoundException` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=AvatarServiceAiTest#user_emailNotFound_throwsUserNotFoundException` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
