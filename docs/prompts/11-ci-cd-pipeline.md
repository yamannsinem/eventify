---
description: Adım 11 · Jenkins pipeline, JaCoCo kalite kapısı, GitHub webhook ve yerel deploy
---

# 11 · CI/CD pipeline

## Rol

Sen Jenkins ile Maven projeleri için çok aşamalı CI/CD hattı kuran bir DevOps mühendisisin.

## Görev

Her push'ta testleri sırayla çalıştıran, kapsam eşiğini uygulayan, AI ajanını koşturan, hata varsa durup hata analizini hazırlayan, başarılıysa uygulamayı yerel olarak deploy edip ayağa kalktığını doğrulayan bir `Jenkinsfile` yaz.

## Bağlam

- [08-ci-cd-pipeline.md](../08-ci-cd-pipeline.md): aşamalar, tetikleme, hata durumu
- [07-test-strategy.md](../07-test-strategy.md): Maven komutları, JaCoCo
- Jenkins Windows'ta çalışır (`localhost:8081`), deploy klasörü `C:/eventify-deploy`, uygulama portu 8090.

## Kurallar

- `mvn` yardımcı fonksiyonu işletim sistemine göre `sh mvnw` ya da `bat mvnw.cmd` çağırır, her zaman `-B`.
- Aşamalar: Checkout → Build → Unit Test → Integration Test → E2E Test → Coverage → AI Agent Test → Deploy → Deploy Kontrol.
- Her test aşaması `post { always { junit ... } }` ile sonuçları yayımlar; E2E sayfa kapsamı, JaCoCo raporu ve AI raporları `archiveArtifacts` ile build'e eklenir.
- JaCoCo tek `jacoco.exec` dosyasına yazar; `jacoco:check` satır %80, dal %70 eşiğini uygular.
- LLM anahtarı Jenkins'te Secret text kimlik bilgisidir, `withCredentials` ile `LLM_API_KEY` ortam değişkenine verilir.
- `triggers { githubPush(); pollSCM('H/5 * * * *') }`, `options { timeout(time: 60, unit: 'MINUTES') }`, `MAVEN_OPTS` UTF-8 ayarı.
- `post { failure }` bloğu `AiLogAnalyzer`'ı çalıştırır ve raporu arşivler.
- Deploy eski süreci durdurur, jar'ı kopyalar, yeni süreci başlatır; Deploy Kontrol `/actuator/health` `UP` olana kadar en fazla 60 saniye bekler.
- ngrok kural dosyası yalnızca `POST /github-webhook/` isteğini geçirir.

## Kaçınılacaklar

- Anahtarı `Jenkinsfile`'a ya da konsola yazmak.
- Başarısız bir aşamadan sonra deploy etmek.
- Jenkins'in bütün arayüzünü internete açmak.

## Çıktı

`Jenkinsfile`, `pom.xml` içindeki JaCoCo, surefire ve failsafe ayarları, ngrok kural dosyası.

## Kabul kriterleri

- [ ] Push sonrası build "Started by GitHub push" ile başlar.
- [ ] Bilerek bozulan bir iş kuralı pipeline'ı durdurur, deploy yapılmaz, hata analizi build'e eklenir.
- [ ] Başarılı build'de uygulama `http://localhost:8090` adresinde açılır.
