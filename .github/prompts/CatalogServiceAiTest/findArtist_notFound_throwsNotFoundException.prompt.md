---
description: "F-07, AI · Sanatçı bulunamadığında NotFoundException fırlatılır"
---

# CatalogServiceAiTest · findArtist_notFound_throwsNotFoundException

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`CatalogServiceAiTest` sınıfına `findArtist_notFound_throwsNotFoundException` adlı test metodunu yaz. Test şunu doğrular: **Sanatçı bulunamadığında NotFoundException fırlatılır**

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

- **Given** Sanatçı deposunda ilgili ID'ye ait sanatçı bulunmamaktadır
- **When** findArtist çağrıldığında
- **Then**
  - NotFoundException fırlatılır
  - Hata mesajının 'Sanatçı bulunamadı' olduğu doğrulanır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Sanatçı bulunamadığında NotFoundException fırlatılır")` ve `@Tag("F-07")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`CatalogServiceAiTest` sınıfında tek bir `findArtist_notFound_throwsNotFoundException` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=CatalogServiceAiTest#findArtist_notFound_throwsNotFoundException` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
