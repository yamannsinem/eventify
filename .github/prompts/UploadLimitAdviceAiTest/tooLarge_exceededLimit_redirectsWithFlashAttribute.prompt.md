---
description: "F-22, AI · Yükleme limiti aşıldığında avatar hatası flash attribute olarak eklenir ve profil sayfasına yönlendirilir"
---

# UploadLimitAdviceAiTest · tooLarge_exceededLimit_redirectsWithFlashAttribute

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`UploadLimitAdviceAiTest` sınıfına `tooLarge_exceededLimit_redirectsWithFlashAttribute` adlı test metodunu yaz. Test şunu doğrular: **Yükleme limiti aşıldığında avatar hatası flash attribute olarak eklenir ve profil sayfasına yönlendirilir**

## Bağlam

- **F-22 · Profil fotoğrafı ve telefon:** Giriş yapmış kullanıcı Profilim sayfasından JPG, PNG ya da WebP biçiminde en fazla 2 MB fotoğraf yükler. Tür dosya adından değil içerikten anlaşılır, görsel olmayan dosya reddedilir. Yeni fotoğraf eskisinin yerine geçer, fotoğraf kaldırılabilir. Fotoğraf üst menüde adın yanında görünür, fotoğraf yoksa adın baş harfi görünür. Telefon isteğe bağlıdır, 05xx xxx xx xx biçiminde olmalıdır, boş bırakılırsa silinir ve organizatör başvurusunda hazır gelir. Hesabım sayfasında telefon ve fotoğraf durumu görünür.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)
- Test edilen: `com.eventify.common.web.UploadLimitAdvice` (`src/main/java/com/eventify/common/web/UploadLimitAdvice.java`)
- Kapsanmayan metotlar (JaCoCo):
  - tooLarge (satır 13): 2/2 satır, 0/0 dal çalışmadı
- Test dosyası: `src/test/java/com/eventify/ai/generated/UploadLimitAdviceAiTest.java`

## Senaryo

- **Given** UploadLimitAdvice nesnesi ve boş bir RedirectAttributes
- **When** tooLarge metodu çağrıldığında
- **Then**
  - Dönen yönlendirme adresi redirect:/me/profile olmalıdır
  - Flash attribute olarak avatarError anahtarıyla Fotoğraf en fazla 2 MB olabilir. eklenmelidir

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Yükleme limiti aşıldığında avatar hatası flash attribute olarak eklenir ve profil sayfasına yönlendirilir")` ve `@Tag("F-22")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`UploadLimitAdviceAiTest` sınıfında tek bir `tooLarge_exceededLimit_redirectsWithFlashAttribute` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=UploadLimitAdviceAiTest#tooLarge_exceededLimit_redirectsWithFlashAttribute` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
