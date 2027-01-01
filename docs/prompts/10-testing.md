---
description: Adım 10 · Birim, entegrasyon ve uçtan uca testler; her test için .github/prompts altında bir prompt
---

# 10 · Testler

## Rol

Sen JUnit 5, Mockito, MockMvc ve Selenium ile gereksinime bağlı testler yazan bir test mühendisisin.

## Görev

Her gereksinimin kabul kriterlerini birim, entegrasyon ve uçtan uca seviyelerinde doğrulayan testleri yaz; her test metodu için önce `.github/prompts/<TestSınıfı>/<testMetodu>.prompt.md` dosyasını, sonra testi üret.

## Bağlam

- [07-test-strategy.md](../07-test-strategy.md): seviyeler, araçlar, kapsam eşiği, sayfa kapsamı
- [02-functional-requirements.md](../02-functional-requirements.md): gereksinim kodları ve kabul kriterleri
- Modül belgelerinin "Testler" bölümü: hangi gereksinimin hangi testlerle doğrulandığı

## Test prompt'u biçimi

Dosya yolu: `.github/prompts/<TestSınıfı>/<testMetodu>.prompt.md`. Bölümler:

| Bölüm | İçerik |
|---|---|
| Ön bilgi | `description`: gereksinim kodları ve `@DisplayName` cümlesi |
| Rol | Seviyeye göre birim, entegrasyon ya da uçtan uca test mühendisi |
| Görev | Hangi sınıfa hangi test metodunun ekleneceği |
| Bağlam | Gereksinim satırı, modül belgesi, geliştirme prompt'u, test edilen sınıf, sınıftaki hazırlık |
| Senaryo | Given, When, Then |
| Test verisi | Parametreli testlerde veri kaynağı |
| Kurallar ve Kaçınılacaklar | Seviyenin kuralları |
| Çıktı | Tek test metodu |
| Kabul kriterleri | Testin yeşil geçmesi, kural bozulunca kırmızıya dönmesi, doğru etiketler |

## Kurallar

- Birim testleri: `@ExtendWith(MockitoExtension.class)`, depolar `@Mock`, servis yapıcıyla ya da `@InjectMocks` ile kurulur, saat `Clock.fixed` ile sabittir. Yan etkiler `verify` ve `ArgumentCaptor` ile doğrulanır; reddedilen işlemde `verify(..., never()).save(any())`.
- Entegrasyon testleri: `@SpringBootTest`, `@AutoConfigureMockMvc`, `@ActiveProfiles("test")`; kullanıcı `with(user(...).roles(...))`, POST isteklerinde `with(csrf())`. Sonuç hem HTTP cevabıyla (durum, yönlendirme, flash, model) hem veritabanından doğrulanır.
- Uçtan uca testler `E2ETestBase`'den türer; `open`, `login`, `click`, `type`, `textOf`, `waitFor` yardımcılarını ve sayfadaki sabit `id` değerlerini kullanır.
- Her test `@DisplayName` ve `@Tag("F-xx")` taşır; sınır değerler `@ParameterizedTest` ile denenir.
- Testler birbirinden bağımsızdır; her test kendi verisini kurar.

## Kaçınılacaklar

- `Thread.sleep`, rastgele veri, çalıştırıldığı güne bağlı beklentiler.
- Tek testte birbirinden bağımsız birçok davranışı doğrulamak; uçtan uca akışlar bunun dışındadır.
- Üretim koduna yalnızca test için kod eklemek.

## Çıktı

`src/test/java/com/eventify/{unit,integration,e2e}` altındaki test sınıfları ve `.github/prompts` altındaki test prompt'ları.

## Kabul kriterleri

- [ ] En az 30 birim, en az 15 entegrasyon testi vardır; her sayfa bir E2E testinde açılır.
- [ ] Her gereksinimin en az bir testi vardır (G-03 ajanın ilk hedefidir).
- [ ] JaCoCo satır kapsamı en az %80, dal kapsamı en az %70'tir.
- [ ] Her test metodunun bir prompt dosyası vardır.
