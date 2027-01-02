---
description: "F-06 · Tarih filtresi veritabanında uygulanır, geçmiş etkinlik hiç listelenmez (bugün 22 Aralık 2026 Salı 12:00)"
---

# EventSearchIT · search_filtersByDate

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`EventSearchIT` sınıfına `search_filtersByDate` adlı parametreli test metodunu yaz. Test şunu doğrular: **Tarih filtresi veritabanında uygulanır, geçmiş etkinlik hiç listelenmez (bugün 22 Aralık 2026 Salı 12:00)**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `EventService.search / searchAll · EventSpecifications (veritabanında arama)`
- Test dosyası: `src/test/java/com/eventify/integration/EventSearchIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe kayıtlıdır. `EventService` testte gerçek depolarla ve saati 22 Aralık 2026 Salı 12:00 (İstanbul) olan sabit bir `Clock` ile kurulur. `event(ad, sanatçı, mekan, şehir, kategori, zaman, fiyat)` yardımcısı kategori ve sanatçıyı yoksa oluşturur, her etkinliğe yeni bir 5 x 10 mekan açar.

## Senaryo

- **Given** dün, bu akşam, yarın, cumartesi, pazar, 30 Aralık ve 5 Ocak 2027 olmak üzere yedi etkinlik
- **When** parametredeki tarih filtresiyle ilk sayfa aranır
- **Then**
  - toplam sonuç sayısı satırdaki beklenen sayıdır
  - dünkü etkinlik hiçbir filtrede görünmez

## Test verisi

```java
@CsvSource({
        "today, 1",
        "tomorrow, 1",
        "weekend, 2",
        "week, 4",
        "month, 5",
        "nextmonth, 1",
        "'', 6"
})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Tarih filtresi veritabanında uygulanır, geçmiş etkinlik hiç listelenmez (bugün 22 Aralık 2026 Salı 12:00)")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`EventSearchIT` sınıfına eklenecek tek bir `search_filtersByDate` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventSearchIT#search_filtersByDate'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
