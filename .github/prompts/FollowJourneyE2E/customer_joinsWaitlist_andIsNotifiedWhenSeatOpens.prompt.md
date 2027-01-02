---
description: "F-23 · Müşteri tükenen etkinlikte bekleme listesine girer, başka müşteri biletini iptal edince bildirimle haber alır"
---

# FollowJourneyE2E · customer_joinsWaitlist_andIsNotifiedWhenSeatOpens

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`FollowJourneyE2E` sınıfına `customer_joinsWaitlist_andIsNotifiedWhenSeatOpens` adlı test metodunu yaz. Test şunu doğrular: **Müşteri tükenen etkinlikte bekleme listesine girer, başka müşteri biletini iptal edince bildirimle haber alır**

## Bağlam

- **F-23 · Bekleme listesi:** Müşteri tükenen ve henüz başlamamış etkinlikte bekleme listesine girer. Boş koltuk varken ya da satış kapanmışken giremez, ikinci kez girse de tek kayıt olur. Bir bilet iptal edilince listedeki herkese "koltuk açıldı" bildirimi gider ve etkinliğin listesi boşalır. Müşteri listeden çıkabilir, bekleme listeleri Takip ettiklerim sayfasında görünür. Organizatör ve admin listeye giremez.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Sanatçı sayfası, zil, Favorilerim, kategori takibi, Senin için ve tükenen etkinlikte bekleme listesi`
- Test dosyası: `src/test/java/com/eventify/e2e/FollowJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** organizatör Ayşe, müşteriler Can ve Ali Demir; İstanbul'da 1 x 2 koltuklu "Kulis Sahne"de "Kulis Gecesi" ve iki koltuğun ikisi de Ali'ye satılmış
- **When** Can etkinlik sayfasından bekleme listesine girer ve Takip ettiklerim'i açar; Ali Biletlerim'den A1 biletini iptal eder; Can yeniden girip zildeki bildirimi açar
- **Then**
  - sayfada "Tükendi" ve listeye girince "Bekleme listesine eklendin" mesajı görünür
  - Takip ettiklerim'in bekleme listesi bölümünde "Kulis Gecesi" görünür
  - Ali'ye iptal başarı mesajı görünür
  - Can'ın zilinde 1 görünür ve bildirim listesinde "Kulis Gecesi etkinliğinde koltuk açıldı" yazar

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Müşteri tükenen etkinlikte bekleme listesine girer, başka müşteri biletini iptal edince bildirimle haber alır")` ve `@Tag("F-23")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`FollowJourneyE2E` sınıfına eklenecek tek bir `customer_joinsWaitlist_andIsNotifiedWhenSeatOpens` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowJourneyE2E#customer_joinsWaitlist_andIsNotifiedWhenSeatOpens'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
