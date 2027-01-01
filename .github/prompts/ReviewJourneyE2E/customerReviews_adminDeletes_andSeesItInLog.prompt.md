---
description: "F-24, F-25 · Müşteri katıldığı etkinliği Biletlerim'den puanlar, admin yorumu siler ve işlem kaydında görür"
---

# ReviewJourneyE2E · customerReviews_adminDeletes_andSeesItInLog

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`ReviewJourneyE2E` sınıfına `customerReviews_adminDeletes_andSeesItInLog` adlı test metodunu yaz. Test şunu doğrular: **Müşteri katıldığı etkinliği Biletlerim'den puanlar, admin yorumu siler ve işlem kaydında görür**

## Bağlam

- **F-24 · Etkinlik değerlendirme:** Etkinlik başladıktan sonra o etkinliğe aktif (ödenmiş, iptal edilmemiş) bileti olan müşteri 1-5 puan ve isteğe bağlı en fazla 500 karakter yorum bırakır. Her müşteri bir etkinliği bir kez değerlendirir. Etkinlik sayfasında ortalama puan (bir ondalık) ve yorumlar en yeniden eskiye görünür, yorumcunun soyadı baş harfiyle kısaltılır. Müşteri kendi yorumunu, admin her yorumu silebilir.
- **F-25 · İşlem kaydı:** Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez.
- Modül belgesi: [docs/modules/review.md](../../../docs/modules/review.md)
- Geliştirme prompt'u: [docs/prompts/09-review.md](../../../docs/prompts/09-review.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Biletlerim → değerlendirme, etkinlik sayfasında yorum silme, İşlem kaydı`
- Test dosyası: `src/test/java/com/eventify/e2e/ReviewJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** Ali Can Yılmaz'ın 2 gün önce yapılmış "Sonbahar Caz Akşamı" için ödenmiş bileti var, Demo Admin kayıtlı
- **When** Ali Biletlerim'den "Değerlendir"e basar, 4 yıldız ve yorum gönderir; admin etkinlik sayfasında yorumu siler ve İşlem kaydını açar
- **Then**
  - "eklendi" mesajı, ortalama "4,0" ve "Ali Y." görünür
  - admin silince "Yorum silindi." ve `no-reviews` görünür
  - işlem kaydında "Yorum silindi" ve "ali@eventify.local" görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Müşteri katıldığı etkinliği Biletlerim'den puanlar, admin yorumu siler ve işlem kaydında görür")` ve `@Tag("F-24")` `@Tag("F-25")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`ReviewJourneyE2E` sınıfına eklenecek tek bir `customerReviews_adminDeletes_andSeesItInLog` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=ReviewJourneyE2E#customerReviews_adminDeletes_andSeesItInLog'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
