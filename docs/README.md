# eventify dokümantasyonu

Bu klasör eventify'ın katmanlı dokümantasyonudur. Proje **PDD (Prompt Driven Development)** yaklaşımıyla yürütülür: önce ne yapılacağı belgelenir, sonra her geliştirme adımı bu belgelere bağlanan bir prompt'la tarif edilir, kod ve testler bu prompt'lardan üretilir ve gözden geçirilir.

## Katmanlar

```text
docs/
├── 01-project-overview.md ............ Katman 1 · Proje: amaç, roller, modüller
├── 02-functional-requirements.md ..... Katman 1 · Gereksinimler (F-01…F-20, G-01…G-07, D-01) ve adres tablosu
├── 03-technical-architecture.md ...... Katman 1 · Paketler, Spring katmanları, teknolojiler
├── 04-database-design.md ............. Katman 1 · 11 tablo ve ilişkiler
├── 05-ui-ux-guidelines.md ............ Katman 1 · Sayfalar, menüler, renkler, Selenium id kuralı
├── 06-authentication-authorization.md  Katman 1 · Giriş, roller, CSRF, sahiplik kontrolü
├── 07-test-strategy.md ............... Katman 1 · Test seviyeleri, kapsam, izlenebilirlik
├── 08-ci-cd-pipeline.md .............. Katman 1 · Jenkins aşamaları, webhook, deploy
├── 09-ai-test-agent.md ............... Katman 1 · AI kapsam ajanı ve AI test ajanı: adımlar ve raporlar
├── modules/ .......................... Katman 2 · 4 modül ve destek bölümü: her birinin gereksinimleri, sayfaları, sınıfları, testleri
├── prompts/ .......................... Katman 3 · 13 geliştirme prompt'u, uygulama sırasıyla
│   └── ai-agent/ ..................... Ajanın çalışırken LLM'e gönderdiği prompt'lar
└── tasarim/ .......................... Ekran görüntüleri ve arayüz taslakları

.github/prompts/<TestSınıfı>/<testMetodu>.prompt.md ... Katman 4 · Her test metodunun prompt'u
```

Her katman bir üstündekine bağlanır: bir test prompt'u hangi geliştirme prompt'undan, o prompt hangi modül belgesinden, modül belgesi hangi gereksinim kodundan geldiğini gösterir. Böylece bir gereksinimden ona ait koda ve teste, bir testten de hangi gereksinimi doğruladığına iki yönlü gidilebilir.

## PDD akışı

```mermaid
flowchart LR
    A["02 · Gereksinim<br/>F-xx kodu ve kabul kriteri"] --> B["modules/ · Modül belgesi<br/>sayfa, adres, sınıf"]
    B --> C["prompts/ · Geliştirme prompt'u<br/>Rol, Görev, Bağlam, Kurallar"]
    C --> D["Kod<br/>src/main/java"]
    C --> E[".github/prompts · Test prompt'u<br/>Given-When-Then"]
    E --> F["Test<br/>@Tag(F-xx)"]
    F --> G["Jenkins<br/>unit · IT · E2E · JaCoCo · AI ajanları"]
    G -. "eksik ya da zayıf gereksinim" .-> A
```

1. Yeni bir davranış önce [02-functional-requirements.md](02-functional-requirements.md) içine kodu ve kabul kriterleriyle yazılır.
2. İlgili modül belgesi (`modules/`) sayfa, adres ve sınıf düzeyinde güncellenir.
3. Geliştirme prompt'u (`prompts/`) yazılır ya da güncellenir; kod bu prompt'la üretilir ve gözden geçirilir.
4. Her test için `.github/prompts/<TestSınıfı>/<testMetodu>.prompt.md` dosyası yazılır; test bu prompt'tan üretilir ve gereksinim kodunu `@Tag` ile taşır.
5. Jenkins bütün testleri ve AI ajanlarını çalıştırır. Kapsam ajanı JaCoCo'nun kırmızı satırları için yeni test ve test prompt'u ekler; test ajanının bulduğu eksikler 1. adıma geri döner.

## Prompt biçimi

Bütün prompt'lar aynı bölümlerden oluşur:

| Bölüm | İçerik |
|---|---|
| Rol | Modelin hangi uzman gibi davranacağı |
| Görev | Tek cümlelik, ölçülebilir iş |
| Bağlam | Bağlı olduğu belgeler, gereksinim kodları, sınıflar, test verisi |
| Senaryo | Yalnızca test prompt'larında: Given, When, Then |
| Kurallar | Uyulması gereken teknik kurallar |
| Kaçınılacaklar | Yapılmaması gerekenler |
| Çıktı | Üretilecek dosya ya da kod parçası |
| Kabul kriterleri | İşin bittiğini gösteren kontrol listesi |
