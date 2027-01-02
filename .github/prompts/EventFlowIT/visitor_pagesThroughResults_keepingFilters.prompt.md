---
description: "F-06 · 12'den fazla sonuçta liste sayfalara bölünür, sonraki sayfa linki filtreleri korur"
---

# EventFlowIT · visitor_pagesThroughResults_keepingFilters

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`EventFlowIT` sınıfına `visitor_pagesThroughResults_keepingFilters` adlı test metodunu yaz. Test şunu doğrular: **12'den fazla sonuçta liste sayfalara bölünür, sonraki sayfa linki filtreleri korur**

## Bağlam

- **F-06 · Etkinlik arama:** Yalnızca yaklaşan etkinlikler listelenir. Metin araması etkinlik adı, sanatçı, mekan, şehir ve kategoride büyük küçük harf ve Türkçe karakter fark etmeden yapılır (ör. "tolga cevik" yazınca Tolga Çevik bulunur). Şehir listesi yalnızca yaklaşan etkinliği olan şehirleri etkinlik sayısıyla, en kalabalıktan başlayarak gösterir. Tarih filtresinde bugün, yarın, bu hafta sonu, bu hafta (pazara kadar), bu ay, gelecek ay ve tarih aralığı seçenekleri vardır; tarih aralığının iki ucu da dahildir, başlangıç ile bitiş ters girilirse yer değiştirilir. Kategori ve ücretsiz filtreleri de vardır. Sonuçlar tarihe göre sıralı ve sayfa başına 12 etkinlik olarak gelir; sayfa linkleri seçili filtreleri korur.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events, /organizer/events, /admin/events, /api/events · etkinlik controller'ları`
- Test dosyası: `src/test/java/com/eventify/integration/EventFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe (`ayse@eventify.local`), "Tiyatro" kategorisi, "Kent Tiyatrosu" sanatçısı, Ankara'daki "Gar Sahnesi" (8 x 16) ve Ayşe'nin yaklaşan "Hamlet" etkinliği vardır.

## Senaryo

- **Given** Ankara'daki Gar Sahnesi'nde Hamlet ile birlikte 13 yaklaşan etkinlik var
- **When** ziyaretçi `/events?city=Ankara` ve sonra `page=1` ile ikinci sayfayı açar
- **Then**
  - ilk sayfada "1 / 2" yazar, sonraki sayfa linki `city=Ankara&page=1` olur, önceki sayfa linki yoktur
  - ikinci sayfada toplam 13 görünür, en son tarihli "Ankara Gecesi 12" vardır, "Ankara Gecesi 11" yoktur ve önceki sayfa linki vardır

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("12'den fazla sonuçta liste sayfalara bölünür, sonraki sayfa linki filtreleri korur")` ve `@Tag("F-06")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`EventFlowIT` sınıfına eklenecek tek bir `visitor_pagesThroughResults_keepingFilters` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=EventFlowIT#visitor_pagesThroughResults_keepingFilters'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
