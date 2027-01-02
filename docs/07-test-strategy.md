# 07 · Test stratejisi

## Test seviyeleri

| Seviye | Araç | Ne test edilir | Dosya adı | Maven | Jenkins aşaması |
|---|---|---|---|---|---|
| Birim | JUnit 5, Mockito | Servislerin iş kuralları, sınır değerler, sahiplik kontrolleri; depolar taklit edilir, saat sabittir | `*Test.java` | surefire | Unit Test |
| Entegrasyon | Spring Boot Test, MockMvc, H2 | Controller + servis + veritabanı birlikte: adresler, yönlendirmeler, flash mesajları, rol yetkileri, kayıtların veritabanına yazılması | `*IT.java` | failsafe | Integration Test |
| Uçtan uca | Selenium, headless Chrome | Her rolün tarayıcıdaki gerçek akışı; uygulamadaki her sayfa en az bir testte açılır | `*E2E.java` | failsafe, `-Dit.test=*E2E` | E2E Test |
| AI kapsam ajanı | LLM API, JaCoCo, JavaCompiler | JaCoCo'nun kırmızı satırları için LLM'e birim testi yazdırır, derleyip çalıştırır, geçeni projeye ekler | `ai/AiCoverageAgent.java` | failsafe, `-Dit.test=AiCoverageAgent` | AI Coverage Agent |
| AI test ajanı | LLM API, Java HttpClient | Gereksinim kapsamı ve LLM'in ürettiği HTTP senaryoları | `ai/AiTestAgent.java` | failsafe, `-Dit.test=AiTestAgent` | AI Agent Test |

## Test sayıları

| Seviye | Test metodu | Sınıf |
|---|---|---|
| Birim | 80 metot, 181 çalıştırma | 19 (`*ServiceTest`, `FormValidationTest`, `TurkishTextTest`, `LoginAttemptsTest`, `UserSessionsTest`, `PromptFileTest`, `CoverageAgentRulesTest`) |
| Entegrasyon | 55 metot, 214 çalıştırma | 11 (`*IT`; `EventSearchIT` aramayı gerçek sorguyla, `TicketFlowIT` aynı koltuğa aynı anda basan 10 müşteriyi dener) |
| Uçtan uca (Selenium) | 23 | 11 (`*E2E`), 37 sayfanın hepsi açılır |
| AI ajanları | 3 | `AiCoverageAgent`, `AiTestAgent`, `AiLogAnalyzer` |
| AI'ın eklediği birim testleri | pipeline'a göre artar | `ai/generated/*AiTest` |

Parametreli testler birden fazla kez çalıştığı için Maven'ın gösterdiği çalışma sayısı metot sayısından büyüktür (örneğin yetki matrisi tek metottur ama 30 sayfa x 4 rolden oluşan 120 satırının her biri ayrı çalışır).

## Kurallar

- Her test metodu bir `@DisplayName` cümlesi ve doğruladığı gereksinimin kodunu `@Tag("F-xx")` ile taşır. Bir test birden fazla gereksinimi doğrulayabilir.
- Sınır değerler parametreli testlerle denenir: koltuk sayısı 0, 1, 4, 5; iptal için 23, 24, 25 saat; form alanlarında sınırın bir altı, sınır ve bir üstü (`FormValidationTest`: şifre 7/8/64/65, fiyat -1/0/100000/100001, sıra 0/1/26/27, mesaj 9/10/2000/2001 gibi).
- Birim testlerinde saat `Clock.fixed(...)` ile sabitlenir; testler çalıştırıldığı güne bağlı değildir.
- Entegrasyon testleri `@ActiveProfiles("test")` ile H2 kullanır; her test kendi verisini kurar ve sonra temizler.
- Selenium testleri `E2ETestBase`'den türer: rastgele port, headless Chrome, 10 saniyelik `WebDriverWait`, `Thread.sleep` yok.
- Rol yetkileri `src/test/resources/yetki-matrisi.csv` tablosundan parametreli testle doğrulanır.
- Her testin prompt'u `.github/prompts/<TestSınıfı>/<testMetodu>.prompt.md` dosyasındadır (bkz. [prompts/10-testing.md](prompts/10-testing.md)).

## Gereksinim izlenebilirliği

`@Tag` etiketleri gereksinim ile test arasında bir izlenebilirlik matrisi oluşturur:

- Bir gereksinimin bütün testleri tek komutla çalışır: `./mvnw verify '-Dgroups=F-11'`
- AI ajanı matrisi koddan okur; hiç testi olmayan gereksinimi kesin olarak **Eksik** sayar.
- Modül belgelerindeki (`modules/`) "Testler" bölümü bu etiketlerden çıkarılmıştır.

## Kod kapsamı

- JaCoCo birim, entegrasyon ve E2E testlerinin hepsini aynı `target/jacoco.exec` dosyasına yazar; rapor üç seviyeyi birlikte gösterir.
- Kalite kapısı: satır kapsamı en az **%85**, dal kapsamı en az **%75**. Altına düşerse Coverage aşaması başarısız olur, deploy yapılmaz.
- Demo veri yükleyicileri (`DataInitializer`, `Demo*Initializer`) ve `main` sınıfı ölçüme katılmaz.
- Rapor: `target/site/jacoco/index.html`.

## Sayfa kapsamı

`PageVisitRecorder` E2E testleri sırasında açılan her sayfa adresini kaydeder. En son çalışan `PageCoverageE2E`, Spring'deki bütün `GET` sayfa adreslerini bu kayıtla karşılaştırır; testte hiç açılmamış sayfa kalırsa başarısız olur. Sonuç `target/e2e-sayfa-kapsami.md` dosyasına yazılır.

## Komutlar

| Komut | Ne yapar |
|---|---|
| `./mvnw verify` | Birim ve entegrasyon testleri, JaCoCo raporu |
| `./mvnw verify -DskipUnitTests=true '-Dit.test=*E2E'` | Selenium (E2E) testleri |
| `./mvnw verify -DskipUnitTests=true '-Dit.test=AiCoverageAgent'` | AI kapsam ajanı, önce testler ve `jacoco:report@rapor` çalışmış olmalı, `.env` içinde `LLM_API_KEY` gerekir |
| `./mvnw verify -DskipUnitTests=true '-Dit.test=AiTestAgent'` | AI test ajanı, `.env` içinde `LLM_API_KEY` gerekir |
| `./mvnw verify '-Dgroups=F-11'` | Tek bir gereksinimin testleri |

## İlgili prompt

[prompts/10-testing.md](prompts/10-testing.md)
