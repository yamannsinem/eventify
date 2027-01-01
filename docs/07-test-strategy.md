# 07 · Test stratejisi

## Test seviyeleri

| Seviye | Araç | Ne test edilir | Dosya adı | Maven | Jenkins aşaması |
|---|---|---|---|---|---|
| Birim | JUnit 5, Mockito | Servislerin iş kuralları, sınır değerler, sahiplik kontrolleri; depolar taklit edilir, saat sabittir | `*Test.java` | surefire | Unit Test |
| Entegrasyon | Spring Boot Test, MockMvc, H2 | Controller + servis + veritabanı birlikte: adresler, yönlendirmeler, flash mesajları, rol yetkileri, kayıtların veritabanına yazılması | `*IT.java` | failsafe | Integration Test |
| Uçtan uca | Selenium, headless Chrome | Her rolün tarayıcıdaki gerçek akışı; uygulamadaki her sayfa en az bir testte açılır | `*E2E.java` | failsafe, `-Dit.test=*E2E` | E2E Test |
| AI ajanı | LLM API, Java HttpClient | Gereksinim kapsamı ve LLM'in ürettiği HTTP senaryoları | `ai/AiTestAgent.java` | failsafe, `-Dit.test=AiTestAgent` | AI Agent Test |

## Kurallar

- Her test metodu bir `@DisplayName` cümlesi ve doğruladığı gereksinimin kodunu `@Tag("F-xx")` ile taşır. Bir test birden fazla gereksinimi doğrulayabilir.
- Sınır değerler parametreli testlerle denenir: koltuk sayısı 0, 1, 4, 5; iptal için 23, 24, 25 saat; kupon için süresi dolmuş, kapalı, tükenmiş, ücretsiz sipariş.
- Birim testlerinde saat `Clock.fixed(...)` ile sabitlenir; testler çalıştırıldığı güne bağlı değildir.
- Entegrasyon testleri `@ActiveProfiles("test")` ile H2 kullanır; her test kendi verisini kurar ve sonra temizler.
- Selenium testleri `E2ETestBase`'den türer: rastgele port, headless Chrome, 10 saniyelik `WebDriverWait`, `Thread.sleep` yok.
- Rol yetkileri `src/test/resources/yetki-matrisi.csv` tablosundan parametreli testle doğrulanır.
- Her testin prompt'u `.github/prompts/<TestSınıfı>/<testMetodu>.prompt.md` dosyasındadır (bkz. [prompts/14-testing.md](prompts/14-testing.md)).

## Gereksinim izlenebilirliği

`@Tag` etiketleri gereksinim ile test arasında bir izlenebilirlik matrisi oluşturur:

- Bir gereksinimin bütün testleri tek komutla çalışır: `./mvnw verify '-Dgroups=F-11'`
- AI ajanı matrisi koddan okur; hiç testi olmayan gereksinimi kesin olarak **Eksik** sayar.
- Modül belgelerindeki (`modules/`) "Testler" bölümü bu etiketlerden çıkarılmıştır.

## Kod kapsamı

- JaCoCo birim, entegrasyon ve E2E testlerinin hepsini aynı `target/jacoco.exec` dosyasına yazar; rapor üç seviyeyi birlikte gösterir.
- Kalite kapısı: satır kapsamı en az **%80**, dal kapsamı en az **%70**. Altına düşerse Coverage aşaması başarısız olur, deploy yapılmaz.
- Demo veri yükleyicileri (`DataInitializer`, `Demo*Initializer`) ve `main` sınıfı ölçüme katılmaz.
- Rapor: `target/site/jacoco/index.html`.

## Sayfa kapsamı

`PageVisitRecorder` E2E testleri sırasında açılan her sayfa adresini kaydeder. En son çalışan `PageCoverageE2E`, Spring'deki bütün `GET` sayfa adreslerini bu kayıtla karşılaştırır; testte hiç açılmamış sayfa kalırsa başarısız olur. Sonuç `target/e2e-sayfa-kapsami.md` dosyasına yazılır.

## Komutlar

| Komut | Ne yapar |
|---|---|
| `./mvnw verify` | Birim ve entegrasyon testleri, JaCoCo raporu |
| `./mvnw verify -DskipUnitTests=true '-Dit.test=*E2E'` | Selenium (E2E) testleri |
| `./mvnw verify -DskipUnitTests=true '-Dit.test=AiTestAgent'` | AI ajanı, `.env` içinde `LLM_API_KEY` gerekir |
| `./mvnw verify '-Dgroups=F-22'` | Tek bir gereksinimin testleri |

## İlgili prompt

[prompts/14-testing.md](prompts/14-testing.md)
