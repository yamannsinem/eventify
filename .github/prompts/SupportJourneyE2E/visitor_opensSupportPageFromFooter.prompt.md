---
description: "D-02 · Ziyaretçi footer'dan destek sayfasına, oradan KVKK aydınlatma metnine gider"
---

# SupportJourneyE2E · visitor_opensSupportPageFromFooter

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`SupportJourneyE2E` sınıfına `visitor_opensSupportPageFromFooter` adlı test metodunu yaz. Test şunu doğrular: **Ziyaretçi footer'dan destek sayfasına, oradan KVKK aydınlatma metnine gider**

## Bağlam

- **D-02 · KVKK aydınlatma metni:** 6698 sayılı Kanun kapsamındaki aydınlatma metni (veri sorumlusu, işlenen veriler, amaçlar, hukuki sebepler, aktarım, saklama, haklar, başvuru yolu, çerezler) herkese açık `/kvkk` sayfasındadır; footer, destek sayfası ve kayıt formundan bağlantı verilir.
- Modül belgesi: [docs/modules/contact-support.md](../../../docs/modules/contact-support.md)
- Geliştirme prompt'u: [docs/prompts/08-contact-support.md](../../../docs/prompts/08-contact-support.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Footer, İletişim, Destek ve 404 sayfaları`
- Test dosyası: `src/test/java/com/eventify/e2e/SupportJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** giriş yapmamış ziyaretçi
- **When** footer'daki Sık sorulan sorular linkine, sonra gizlilik bölümündeki KVKK aydınlatma metni bağlantısına tıklar
- **Then**
  - başlık "Destek" olur, `sss`, `gizlilik` ve `kosullar` bölümleri görünür
  - KVKK sayfasında başlık "KVKK aydınlatma metni" olur, `haklar` bölümü görünür ve metinde "6698 sayılı" geçer

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Ziyaretçi footer'dan destek sayfasına, oradan KVKK aydınlatma metnine gider")` ve `@Tag("D-02")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`SupportJourneyE2E` sınıfına eklenecek tek bir `visitor_opensSupportPageFromFooter` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=SupportJourneyE2E#visitor_opensSupportPageFromFooter'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
