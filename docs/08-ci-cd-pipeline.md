# 08 · CI/CD pipeline

Jenkins, uygulamayla aynı Windows bilgisayarda (`localhost:8081`) çalışır. Pipeline tanımı repodaki `Jenkinsfile` dosyasıdır.

## Tetikleme

- **GitHub webhook:** Push olunca GitHub, ngrok tünelinden Jenkins'in `/github-webhook/` adresine haber verir; `githubPush()` tetikleyicisi build'i hemen başlatır.
- **Yedek kontrol:** Tünel kapalıysa Jenkins repoyu 5 dakikada bir kendisi kontrol eder (`pollSCM('H/5 * * * *')`).
- ngrok kural dosyası dışarıdan yalnızca `POST /github-webhook/` isteğini geçirir; Jenkins'in diğer sayfaları internete `404` döner.

## Aşamalar

```mermaid
flowchart LR
    A["Checkout"] --> B["Build"] --> C["Unit Test"] --> D["Integration Test"] --> E["E2E Test"] --> F["Coverage"] --> K["AI Coverage Agent"] --> G["AI Agent Test"] --> H["Deploy"] --> I["Deploy Kontrol"]
    B -. hata .-> X["Deploy yok<br/>AI hata analizi"]
    C -. hata .-> X
    D -. hata .-> X
    E -. hata .-> X
    F -. hata .-> X
    K -. hata .-> X
    G -. hata .-> X
```

| Aşama | Ne yapar | Build'e eklenen |
|---|---|---|
| Checkout | Kodu GitHub'dan çeker | — |
| Build | Projeyi temizleyip derler (`clean compile`) | — |
| Unit Test | Birim testleri | JUnit sonuçları |
| Integration Test | Entegrasyon testleri | JUnit sonuçları |
| E2E Test | Selenium testleri | JUnit sonuçları, `e2e-sayfa-kapsami.md` |
| Coverage | JaCoCo raporu ve kalite kapısı (%80 satır, %70 dal) | `target/site/jacoco/**` |
| AI Coverage Agent | JaCoCo'nun kırmızı satırları için LLM'e birim testi yazdırır, derleyip çalıştırır, geçeni `ai/generated` klasörüne ekler; LLM anahtarı Jenkins kimlik bilgisinden gelir | JUnit sonuçları, `kapsam-raporu.md`, `kapsam-llm-kayitlari.md`, `yeni-testler/**` |
| AI Agent Test | AI test ajanı; LLM anahtarı Jenkins kimlik bilgisinden gelir | JUnit sonuçları, `target/ai-agent/*.md` |
| Deploy | Eski sürümü durdurur, jar'ı `C:/eventify-deploy` klasörüne kopyalayıp 8090 portunda başlatır | — |
| Deploy Kontrol | `/actuator/health` adresi `UP` dönene kadar bekler, 60 saniyede açılmazsa başarısız olur | — |

## Hata durumu

- Bir aşama başarısız olursa sonraki aşamalar çalışmaz; eski sürüm çalışmaya devam eder.
- `post { failure }` bloğu `AiLogAnalyzer`'ı çalıştırır: başarısız test raporlarını LLM'e okutur, olası nedeni ve düzeltme önerisini `target/ai-agent/hata-analizi.md` dosyasına yazar.
- Pipeline 60 dakikayı geçerse Jenkins onu durdurur (`timeout`).
- Konsolda Türkçe karakterlerin doğru görünmesi için `MAVEN_OPTS=-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8` ayarlanır.

## Gösterim için sabitlenen build'ler

Jenkins eski build'leri siler; sunumda gösterilecek başarılı ve başarısız build'ler "Keep this build forever" ile sabitlenir.

## İlgili prompt

[prompts/11-ci-cd-pipeline.md](prompts/11-ci-cd-pipeline.md)
