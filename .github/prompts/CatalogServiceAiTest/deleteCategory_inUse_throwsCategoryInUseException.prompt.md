---
description: "F-09, AI · Kategori kullanımda olduğunda CategoryInUseException fırlatılır"
---

# CatalogServiceAiTest · deleteCategory_inUse_throwsCategoryInUseException

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`CatalogServiceAiTest` sınıfına `deleteCategory_inUse_throwsCategoryInUseException` adlı test metodunu yaz. Test şunu doğrular: **Kategori kullanımda olduğunda CategoryInUseException fırlatılır**

## Bağlam

- **F-09 · Katalog yönetimi:** Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı olamaz, mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)
- Test edilen: `com.eventify.event.CatalogService` (`src/main/java/com/eventify/event/CatalogService.java`)
- Kapsanmayan metotlar (JaCoCo):
  - findCities (satır 114): 1/1 satır, 0/0 dal çalışmadı
  - findArtist (satır 94): 1/1 satır, 0/0 dal çalışmadı
  - deleteCategory (satır 74): 1/1 satır, 0/0 dal çalışmadı
- Test dosyası: `src/test/java/com/eventify/ai/generated/CatalogServiceAiTest.java`

## Senaryo

- **Given** Kategori depoda mevcuttur ancak etkinliğe atanmış durumdadır
- **When** deleteCategory çağrıldığında
- **Then**
  - CategoryInUseException fırlatılır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Kategori kullanımda olduğunda CategoryInUseException fırlatılır")` ve `@Tag("F-09")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`CatalogServiceAiTest` sınıfında tek bir `deleteCategory_inUse_throwsCategoryInUseException` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=CatalogServiceAiTest#deleteCategory_inUse_throwsCategoryInUseException` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
