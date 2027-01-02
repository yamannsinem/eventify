---
description: "F-06, F-07 · Ziyaretçi ana sayfadan etkinlik arar, sonuçtan detay sayfasını açar"
---

# EventJourneyE2E · visitor_searchesEvent_andOpensDetail

## Rol

Sen Selenium WebDriver ile gerçek tarayıcıda kullanıcının baştan sona akışını doğrulayan bir test otomasyon mühendisisin.

## Görev

`EventJourneyE2E` sınıfına `visitor_searchesEvent_andOpensDetail` adlı test metodunu yaz. Test şunu doğrular: **Ziyaretçi ana sayfadan etkinlik arar, sonuçtan detay sayfasını açar**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur.
- **F-07 · Etkinlik ve sanatçı sayfası:** Etkinlik sayfasında tarih, mekan, fiyat ve salon planı görünür; fiyat kategorisi olan etkinlikte koltuklar kategorisine göre renklenir ve kategorilerin sıraları ile fiyatları gösterilir. Olmayan etkinlik için 404 döner. Sanatçı sayfasında sanatçının yaklaşan etkinlikleri listelenir.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `Ana sayfa araması, etkinlik detayı ve organizatörün etkinlik formu`
- Test dosyası: `src/test/java/com/eventify/e2e/EventJourneyE2E.java`
- Sınıftaki hazırlık: `E2ETestBase`: uygulama rastgele portta H2 ile açılır, headless Chrome `--force-prefers-reduced-motion` ile çalışır, `WebDriverWait` 10 saniyedir. `createUser`, `login`, `logout`, `open`, `click`, `type`, `textOf`, `waitFor`, `menuName` yardımcıları vardır.

## Senaryo

- **Given** yaklaşan "Hamlet" (Tiyatro, Gar Sahnesi) ve "Kış Festivali" etkinlikleri
- **When** ziyaretçi ana sayfadaki arama kutusuna "hamlet" yazıp arar, tarih filtresinde "Tarih aralığı seç"i seçer ve sonuçtan detay sayfasını açar
- **Then**
  - sonuç sayısı 1 olur
  - tarih aralığı alanı önce gizlidir, seçimden sonra görünür
  - detay sayfasında başlık "Hamlet", mekan "Gar Sahnesi", sanatçı "Kent Tiyatrosu" görünür

## Kurallar

- Sınıf `E2ETestBase`'den türer; tarayıcıyı ve uygulamayı kendisi açmaz.
- Öğelere sayfadaki sabit `id` değerleriyle eriş; yardımcı metotları (`open`, `login`, `click`, `type`, `textOf`, `waitFor`) kullan.
- Gezinmeyi kullanıcının yaptığı gibi menü ve butonlarla yap; yalnızca başlangıç verisini repository ile kur.
- Her adımın sonucunu sayfada görünen metinle doğrula.
- Metoda `@DisplayName("Ziyaretçi ana sayfadan etkinlik arar, sonuçtan detay sayfasını açar")` ve `@Tag("F-06")` `@Tag("F-07")` ekle.

## Kaçınılacaklar

- `Thread.sleep`; bekleme `WebDriverWait` ile yapılır.
- CSS sınıfı ya da metin konumuna bağlı kırılgan seçiciler; önce `id` kullanılır.
- Akışı adres çubuğuna yazarak kısaltmak (senaryo doğrudan adres açmıyorsa).
- Kodda yorum satırı.

## Çıktı

`EventJourneyE2E` sınıfına eklenecek tek bir `visitor_searchesEvent_andOpensDetail` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventJourneyE2E#visitor_searchesEvent_andOpensDetail'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
