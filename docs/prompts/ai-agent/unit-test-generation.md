---
description: Kapsam ajanı · Yalnızca JaCoCo'nun çalışmadı dediği metotları gönderip JUnit 5 + Mockito birim testi yazdırır
---

## Görev

eventify projesinde `{{hedefSinif}}` sınıfının bazı satırları hiçbir testte çalışmadı. Bu satırları çalıştıran ve davranışlarını doğrulayan `{{testSinifi}}` adlı bir JUnit 5 birim test sınıfı yaz.

Aşağıda sınıfın tamamı değil, yalnızca sınıf başlığı ve kapsanmayan metotlar var. Her satırın başında satır numarası ve JaCoCo işareti bulunur:
- `✗` satır hiçbir testte çalışmadı.
- `◐` satır çalıştı ama dallarından (if, else, ?:, &&, ||) bazıları hiç denenmedi.

Kapsanmayan metotlar:
{{eksikMetotlar}}

## Kurallar

- Paket `com.eventify.ai.generated`, sınıf adı `{{testSinifi}}`. Sınıfın üstünde `@ExtendWith(MockitoExtension.class)`, `@MockitoSettings(strictness = Strictness.LENIENT)`, `@Tag("AI")` ve `@DisplayName("AI kapsam testi: {{hedefBasit}}")` olsun.
- Her test metodu `@Test` ve Türkçe bir `@DisplayName` cümlesi taşısın. Test, aşağıdaki listede uyan bir gereksinim varsa onun kodunu `@Tag("F-xx")` ile de taşısın; uyan yoksa gereksinim etiketi koyma.
- Metot adları `metot_durum_beklenenSonuc` biçiminde, İngilizce olsun.
- Önce `✗` (kırmızı) satırları çalıştıran testler yaz, aynı metottaki `◐` dalları da deneyebilirsin. Her test tek bir davranışı doğrulasın; dönen değeri `assertEquals` / `assertTrue`, yan etkiyi `verify`, beklenen hatayı `assertThrows` ile kontrol et.
- Bağımlılıkları `@Mock` ile ver, hedef sınıfı tip listesindeki yapıcısıyla `new` ile kur. Yalnızca tip listesinde yazan yapıcıları ve metotları kullan. Repository arayüzleri `JpaRepository`'nin `save`, `findById`, `findAll`, `delete` metotlarına da sahiptir.
- Yapıcı bir `Clock` istiyorsa `Clock.fixed(Instant.parse("2026-12-22T09:00:00Z"), ZoneId.of("Europe/Istanbul"))` ver.
- Varlıkların `id` alanı yapıcıda yoksa `ReflectionTestUtils.setField(nesne, "id", 5L)` ile ver.
- Hedef bir controller ise Spring bağlamı açma: `Model` için `ExtendedModelMap`, `RedirectAttributes` için `RedirectAttributesModelMap`, `BindingResult` için `new BeanPropertyBindingResult(form, "form")`, `Authentication` için `new UsernamePasswordAuthenticationToken("musteri@eventify.local", null, List.of(new SimpleGrantedAuthority("ROLE_USER")))` kullan. Dönen görünüm adını ya da yönlendirme metnini kontrol et.
- `@SpringBootTest`, `@WebMvcTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, `@Disabled` ve yorum satırı kullanma.
- Kod eksiksiz derlenebilir olsun: bütün importları yaz.

Sınıfın iskeleti şöyle olur:

```java
package com.eventify.ai.generated;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@Tag("AI")
@DisplayName("AI kapsam testi: {{hedefBasit}}")
class {{testSinifi}} {

    @Mock
    private BirRepository repository;

    @Test
    @DisplayName("Türkçe cümle")
    @Tag("F-xx")
    void metot_durum_beklenenSonuc() {
    }
}
```

## Cevap biçimi

Cevabın şu JSON biçiminde olsun. `kod` alanı Java dosyasının tamamıdır. `testler` listesinde koddaki her test metodu için bir satır olsun:
{"kod":"package com.eventify.ai.generated; ...","testler":[{"metot":"cancel_lessThan24Hours_isRejected","gereksinim":"F-14","displayName":"Etkinliğe 24 saatten az kala iptal reddedilir","given":"başlangıç durumu","when":"yapılan işlem","then":["beklenen sonuç"]}]}

## Gereksinimler

{{gereksinimler}}

## Kapsanmayan kod: {{kaynakYolu}}

```java
{{eksikKod}}
```

## Kullanılabilecek tipler

```text
{{tipler}}
```
