---
description: "F-16, F-18 · Ziyaretçi giriş yapıp sanatçıyı takip eder, yeni etkinlik açılınca zilden bildirimi açar"
---

# FollowJourneyE2E · customer_followsArtist_andOpensNotification

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`FollowJourneyE2E` sınıfına `customer_followsArtist_andOpensNotification` adlı test metodunu yaz. Test şunu doğrular: **Ziyaretçi giriş yapıp sanatçıyı takip eder, yeni etkinlik açılınca zilden bildirimi açar**

## Bağlam

- **F-16 · Sanatçı takibi:** Yalnızca müşteri takip eder. Aynı sanatçı ikinci kez takip edilse de tek kayıt olur. Sanatçı sayfasında takipçi sayısı görünür. Takip bırakılabilir.
- **F-18 · Yeni etkinlik bildirimi:** Organizatör etkinlik oluşturunca sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır. Okunmamış bildirim sayısı zilde görünür. Bildirim açılınca okundu olur ve etkinliğe gider. Müşteri başkasının bildirimini açamaz.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Sanatçı sayfası, zil, Favorilerim, kategori takibi, Senin için ve tükenen etkinlikte bekleme listesi`
- Test dosyası: `src/test/java/com/eventify/e2e/FollowJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** organizatör Ayşe, müşteri Can, "Gri Kuşlar" sanatçısı ve Trabzon'da "Karadeniz Arena" var
- **When** ziyaretçi sanatçı sayfasında "Takip etmek için giriş yap"a basar, Can olarak girer, takip eder; organizatör yeni etkinlik oluşturur; Can zilden bildirimi açar
- **Then**
  - "Gri Kuşlar takip ediliyor" mesajı görünür
  - organizatöre "1 takipçiye bildirim gönderildi" mesajı görünür
  - Can'ın zilinde ve Bildirimler sayfasında 1 okunmamış bildirim görünür
  - bildirim açılınca "Trabzon Rock Gecesi" sayfasına gidilir ve zildeki sayı kaybolur

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Ziyaretçi giriş yapıp sanatçıyı takip eder, yeni etkinlik açılınca zilden bildirimi açar")` ve `@Tag("F-16")` `@Tag("F-18")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`FollowJourneyE2E` sınıfına eklenecek tek bir `customer_followsArtist_andOpensNotification` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowJourneyE2E#customer_followsArtist_andOpensNotification'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
