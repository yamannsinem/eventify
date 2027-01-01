---
description: "F-21, F-25 · Admin kupon oluşturur, kapatır ve işlem kaydını türüne göre süzer"
---

# AdminManagementJourneyE2E · admin_createsAndClosesCoupon_thenFiltersLog

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`AdminManagementJourneyE2E` sınıfına `admin_createsAndClosesCoupon_thenFiltersLog` adlı test metodunu yaz. Test şunu doğrular: **Admin kupon oluşturur, kapatır ve işlem kaydını türüne göre süzer**

## Bağlam

- **F-21 · Kupon yönetimi:** Admin kupon oluşturur: kod 4-20 harf veya rakamdır ve büyük harfe çevrilerek saklanır, indirim %1-90, kullanım hakkı 1-1000 arasındadır, son geçerlilik tarihi bugünden önce olamaz. Aynı kod ikinci kez oluşturulamaz. Admin kuponu kapatıp yeniden açabilir.
- **F-25 · İşlem kaydı:** Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez.
- Modül belgesi: [docs/modules/reporting.md](../../../docs/modules/reporting.md)
- Geliştirme prompt'u: [docs/prompts/11-reporting.md](../../../docs/prompts/11-reporting.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Admin paneli: Kuponlar, İşlem kaydı, Kategoriler, Tüm etkinlikler, Satışlar`
- Test dosyası: `src/test/java/com/eventify/e2e/AdminManagementJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** Demo Admin giriş yapmış
- **When** admin paneldeki Kuponlar kartından "yilbasi30", %30, 50 kullanım kuponunu oluşturur, kapatır; İşlem kaydında "Kupon kapatıldı" türüne göre süzer
- **Then**
  - başarı mesajında "YILBASI30" geçer ve durum önce "Geçerli", kapatınca "Kapalı" olur
  - işlem kaydında önce 2, süzünce 1 kayıt görünür
  - tabloda "YILBASI30" geçer, "Kupon oluşturuldu" geçmez

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Admin kupon oluşturur, kapatır ve işlem kaydını türüne göre süzer")` ve `@Tag("F-21")` `@Tag("F-25")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`AdminManagementJourneyE2E` sınıfına eklenecek tek bir `admin_createsAndClosesCoupon_thenFiltersLog` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminManagementJourneyE2E#admin_createsAndClosesCoupon_thenFiltersLog'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
