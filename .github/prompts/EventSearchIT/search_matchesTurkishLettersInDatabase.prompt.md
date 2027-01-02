---
description: "F-06 · Arama etkinlik adı, sanatçı, mekan ve şehirde Türkçe harf, şapkalı harf ve büyük küçük harf farkı gözetmez"
---

# EventSearchIT · search_matchesTurkishLettersInDatabase

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`EventSearchIT` sınıfına `search_matchesTurkishLettersInDatabase` adlı parametreli test metodunu yaz. Test şunu doğrular: **Arama etkinlik adı, sanatçı, mekan ve şehirde Türkçe harf, şapkalı harf ve büyük küçük harf farkı gözetmez**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `EventService.search / searchAll · EventSpecifications (veritabanında arama)`
- Test dosyası: `src/test/java/com/eventify/integration/EventSearchIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe kayıtlıdır. `EventService` testte gerçek depolarla ve saati 22 Aralık 2026 Salı 12:00 (İstanbul) olan sabit bir `Clock` ile kurulur. `event(ad, sanatçı, mekan, şehir, kategori, zaman, fiyat)` yardımcısı kategori ve sanatçıyı yoksa oluşturur, her etkinliğe yeni bir 5 x 10 mekan açar.

## Senaryo

- **Given** yaklaşan beş etkinlik: "Kâğıt Ev" (Gri Kuşlar, Ankara), "Millî Parklar Sergisi" (Bursa), "Mahkûm" (Gar Sahnesi, Ankara), "Çocuk Tiyatrosu" (İzmir), "Işık Gösterisi" (İstanbul)
- **When** parametredeki düz ya da büyük harfli metinle aranır (örneğin "kagit", "ISIK", "İSTANBUL", "gri kuslar", "SAHNE")
- **Then**
  - yalnızca satırdaki etkinlik döner
  - eşleşme etkinlik adı, sanatçı, mekan ve şehirde veritabanındaki `translate` ve `lower` ile yapılır

## Test verisi

```java
@CsvSource({
        "kagit, Kâğıt Ev",
        "milli, Millî Parklar Sergisi",
        "mahkum, Mahkûm",
        "cocuk, Çocuk Tiyatrosu",
        "ISIK, Işık Gösterisi",
        "İSTANBUL, Işık Gösterisi",
        "gri kuslar, Kâğıt Ev",
        "SAHNE, Mahkûm"
})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Arama etkinlik adı, sanatçı, mekan ve şehirde Türkçe harf, şapkalı harf ve büyük küçük harf farkı gözetmez")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`EventSearchIT` sınıfına eklenecek tek bir `search_matchesTurkishLettersInDatabase` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventSearchIT#search_matchesTurkishLettersInDatabase'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
