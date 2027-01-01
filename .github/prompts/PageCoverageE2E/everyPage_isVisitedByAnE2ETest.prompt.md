---
description: "Gereksinim dışı · Uygulamadaki her sayfa en az bir E2E testinde açılıyor"
---

# PageCoverageE2E · everyPage_isVisitedByAnE2ETest

## Rol

Sen test setinin kendisinin eksiksizliğini ölçen kontroller yazan bir test otomasyon mühendisisin.

## Görev

`PageCoverageE2E` sınıfına `everyPage_isVisitedByAnE2ETest` adlı test metodunu yaz. Test şunu doğrular: **Uygulamadaki her sayfa en az bir E2E testinde açılıyor**

## Bağlam

- Geliştirme prompt'u: [docs/prompts/10-testing.md](../../../docs/prompts/10-testing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `PageVisitRecorder ve RequestMappingHandlerMapping`
- Test dosyası: `src/test/java/com/eventify/e2e/PageCoverageE2E.java`
- Sınıftaki hazırlık: Bu sınıf `@Order(Integer.MAX_VALUE)` ile diğer bütün E2E sınıflarından sonra çalışır (`junit-platform.properties` sınıf sıralayıcısı). `PageVisitRecorder.VISITED` E2E testlerinde açılan sayfa kalıplarını tutar.

## Senaryo

- **Given** diğer E2E testleri çalışmış ve açtıkları sayfaları kaydetmiş (kayıt boşsa test atlanır)
- **When** Spring'deki `com.eventify` paketine ait, JSON dönmeyen bütün `GET` adresleri kayıtla karşılaştırılır
- **Then**
  - `target/e2e-sayfa-kapsami.md` dosyasına her sayfanın durumu yazılır
  - E2E testinde açılmamış sayfa kalırsa adları mesajda listelenerek test başarısız olur

## Kurallar

- Kontrol, diğer E2E sınıflarından sonra çalışacak şekilde `@Order(Integer.MAX_VALUE)` taşır.
- Sayfa listesi elle yazılmaz; Spring'in `RequestMappingHandlerMapping` bilgisinden çıkarılır.
- Açılan sayfalar `PageVisitRecorder` filtresinin kaydından okunur; kayıt boşsa test `assumeFalse` ile atlanır.
- Sonuç Jenkins'te arşivlenmek üzere `target/e2e-sayfa-kapsami.md` dosyasına yazılır.
- Metoda `@DisplayName("Uygulamadaki her sayfa en az bir E2E testinde açılıyor")` ekle; bu test bir gereksinim kodu taşımaz.

## Kaçınılacaklar

- Sayfa listesini test içine sabit yazmak.
- JSON dönen API adreslerini ya da başka paketlerin adreslerini sayfa saymak.
- Eksik sayfa olduğunda yalnızca sayıyı yazmak; eksik adresler mesajda listelenir.
- Kodda yorum satırı.

## Çıktı

`PageCoverageE2E` sınıfına eklenecek tek bir `everyPage_isVisitedByAnE2ETest` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=PageCoverageE2E#everyPage_isVisitedByAnE2ETest'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
