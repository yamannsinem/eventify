---
description: "F-09 · Aynı isimde ikinci sanatçı eklenemez; büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır"
---

# CatalogServiceTest · createArtist_withExistingName_isRejected

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`CatalogServiceTest` sınıfına `createArtist_withExistingName_isRejected` adlı parametreli test metodunu yaz. Test şunu doğrular: **Aynı isimde ikinci sanatçı eklenemez; büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır**

## Bağlam

- **F-09 · Katalog yönetimi:** Organizatör sanatçı ve mekan ekler; aynı isimde iki sanatçı ya da kategori olamaz (büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır), mekanın şehri 81 il listesinden seçilir, mekanda 1-26 sıra ve sırada 1-40 koltuk olur. Admin kategori ekler ve siler; içinde etkinlik olan kategori silinemez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Geliştirme prompt'u: [docs/prompts/05-event-catalog.md](../../../docs/prompts/05-event-catalog.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.event.CatalogService`
- Test dosyası: `src/test/java/com/eventify/unit/CatalogServiceTest.java`
- Sınıftaki hazırlık: `CategoryRepository`, `ArtistRepository` ve `EventRepository` taklit edilir, servis `@InjectMocks` ile kurulur.

## Senaryo

- **Given** depoda "Deniz Aksoy" sanatçısı var; yeni ad parametredeki değer ("Deniz Aksoy", " deniz aksoy ", "DENİZ AKSOY", "DENIZ AKSOY")
- **When** `createArtist` çağrılır
- **Then**
  - her satırda `DuplicateNameException` fırlatılır
  - sanatçı kaydedilmez

## Test verisi

```java
@ValueSource(strings = {"Deniz Aksoy", " deniz aksoy ", "DENİZ AKSOY", "DENIZ AKSOY"})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Aynı isimde ikinci sanatçı eklenemez; büyük küçük harf ve Türkçe İ/I farkı aynı isim sayılır")` ve `@Tag("F-09")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`CatalogServiceTest` sınıfına eklenecek tek bir `createArtist_withExistingName_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=CatalogServiceTest#createArtist_withExistingName_isRejected` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
