---
description: "F-06 · Tarih aralığı iki ucu da dahil eder, ters girilse de çalışır; Pazar günü hafta sonu yalnızca o günü gösterir"
---

# EventSearchIT · search_dateRange_andWeekendOnSunday

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`EventSearchIT` sınıfına `search_dateRange_andWeekendOnSunday` adlı test metodunu yaz. Test şunu doğrular: **Tarih aralığı iki ucu da dahil eder, ters girilse de çalışır; Pazar günü hafta sonu yalnızca o günü gösterir**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `EventService.search / searchAll · EventSpecifications (veritabanında arama)`
- Test dosyası: `src/test/java/com/eventify/integration/EventSearchIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe kayıtlıdır. `EventService` testte gerçek depolarla ve saati 22 Aralık 2026 Salı 12:00 (İstanbul) olan sabit bir `Clock` ile kurulur. `event(ad, sanatçı, mekan, şehir, kategori, zaman, fiyat)` yardımcısı kategori ve sanatçıyı yoksa oluşturur, her etkinliğe yeni bir 5 x 10 mekan açar.

## Senaryo

- **Given** aynı yedi etkinlik; aralık 26 Aralık cumartesi ile 30 Aralık çarşamba
- **When** aralık önce doğru sırada, sonra ters sırada aranır; ayrıca saati 27 Aralık Pazar 12:00 olan bir servisle hafta sonu aranır
- **Then**
  - aralık araması Cumartesi, Pazar ve Gelecek Hafta'yı tarih sırasıyla döner
  - ters sıra aynı sonucu verir
  - pazar günü hafta sonu yalnızca o akşamki "Pazar" etkinliğini döner

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Tarih aralığı iki ucu da dahil eder, ters girilse de çalışır; Pazar günü hafta sonu yalnızca o günü gösterir")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`EventSearchIT` sınıfına eklenecek tek bir `search_dateRange_andWeekendOnSunday` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventSearchIT#search_dateRange_andWeekendOnSunday'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
