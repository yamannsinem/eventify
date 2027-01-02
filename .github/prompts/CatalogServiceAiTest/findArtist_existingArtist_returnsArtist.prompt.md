---
description: "F-07, AI · Mevcut sanatçı getirilir"
---

# CatalogServiceAiTest · findArtist_existingArtist_returnsArtist

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`CatalogServiceAiTest` sınıfına `findArtist_existingArtist_returnsArtist` adlı test metodunu yaz. Test şunu doğrular: **Mevcut sanatçı getirilir**

## Bağlam

- **F-07 · Etkinlik ve sanatçı sayfası:** Etkinlik sayfasında tarih, mekan, fiyat ve salon planı görünür; fiyat kategorisi olan etkinlikte koltuklar kategorisine göre renklenir ve kategorilerin sıraları ile fiyatları gösterilir. Olmayan etkinlik için 404 döner. Sanatçı sayfasında sanatçının yaklaşan etkinlikleri listelenir.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)
- Test edilen: `com.eventify.event.CatalogService` (`src/main/java/com/eventify/event/CatalogService.java`)
- Kapsanmayan metotlar (JaCoCo):
  - findCities (satır 114): 1/1 satır, 0/0 dal çalışmadı
  - findArtist (satır 94): 1/1 satır, 0/0 dal çalışmadı
  - deleteCategory (satır 74): 1/1 satır, 0/0 dal çalışmadı
- Test dosyası: `src/test/java/com/eventify/ai/generated/CatalogServiceAiTest.java`

## Senaryo

- **Given** Sanatçı deposunda ilgili ID ile bir sanatçı bulunmaktadır
- **When** findArtist çağrıldığında
- **Then**
  - İlgili sanatçı nesnesi döner
  - Sanatçı adı doğrulanır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Mevcut sanatçı getirilir")` ve `@Tag("F-07")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`CatalogServiceAiTest` sınıfında tek bir `findArtist_existingArtist_returnsArtist` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=CatalogServiceAiTest#findArtist_existingArtist_returnsArtist` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
