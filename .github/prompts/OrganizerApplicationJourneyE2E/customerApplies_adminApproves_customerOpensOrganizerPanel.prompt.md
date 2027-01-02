---
description: "F-21 · Müşteri Hesabım'dan başvurur, admin onaylar, müşteri yeniden girince organizatör panelini açar"
---

# OrganizerApplicationJourneyE2E · customerApplies_adminApproves_customerOpensOrganizerPanel

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`OrganizerApplicationJourneyE2E` sınıfına `customerApplies_adminApproves_customerOpensOrganizerPanel` adlı test metodunu yaz. Test şunu doğrular: **Müşteri Hesabım'dan başvurur, admin onaylar, müşteri yeniden girince organizatör panelini açar**

## Bağlam

- **F-21 · Organizatör başvurusu:** Müşteri Hesabım sayfasından organizasyon adı, telefon (05xx xxx xx xx), 81 il listesinden il, isteğe bağlı web adresi ve 30-1000 karakterlik açıklamayla organizatör olmak için başvurur. Aynı anda tek bekleyen başvurusu olabilir; organizatör ve admin başvuramaz. Admin onaylarsa kullanıcı organizatör olur ve açık oturumu kapanır. Admin reddederse en az 10 karakterlik gerekçe yazar, müşteri gerekçeyi görür ve yeniden başvurabilir. Sonuçlanmış başvuru yeniden karara bağlanamaz.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Hesabım → Organizatör ol formu, Admin paneli → Organizatör başvuruları`
- Test dosyası: `src/test/java/com/eventify/e2e/OrganizerApplicationJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** müşteri Deniz Kaya ve Demo Admin kayıtlı
- **When** Deniz menüden Hesabım → Organizatör ol sayfasına gider, formu doldurup gönderir ve çıkar; admin panelinden Organizatör başvuruları sayfasını açıp başvuruyu onaylar ve çıkar; Deniz yeniden giriş yapıp menüden Organizatör paneline gider
- **Then**
  - başvuru sonrası başarı mesajı ve "Değerlendiriliyor" durumu görünür
  - admin panelindeki kartta "1 bekliyor" görünür, onaydan sonra durum "Onaylandı" olur
  - Deniz'in menüsünde Organizatör paneli çıkar ve başlık "Organizatör paneli" olur

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Müşteri Hesabım'dan başvurur, admin onaylar, müşteri yeniden girince organizatör panelini açar")` ve `@Tag("F-21")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`OrganizerApplicationJourneyE2E` sınıfına eklenecek tek bir `customerApplies_adminApproves_customerOpensOrganizerPanel` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrganizerApplicationJourneyE2E#customerApplies_adminApproves_customerOpensOrganizerPanel'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
