# 09 · AI ajanları

Projede iki AI ajanı vardır: JaCoCo'nun kırmızı satırları için birim testi yazan **kapsam ajanı** (`AiCoverageAgent`) ve gereksinimlerden HTTP senaryosu üreten **test ajanı** (`AiTestAgent`). İkisi de `src/test/java/com/eventify/ai` paketindedir ve Jenkins'te Coverage aşamasından sonra, deploy'dan önce çalışır. OpenAI uyumlu bir LLM API'siyle konuşur; anahtar ve adres `.env` dosyasından (`LLM_API_KEY`, `LLM_BASE_URL`, `LLM_MODEL`, `LLM_TOKENS_PER_MINUTE`) ya da Jenkins kimlik bilgisinden gelir; varsayılan sağlayıcı Google AI Studio'nun ücretsiz planıyla Gemini'dir (`gemini-3.8-flash`, OpenAI uyumlu adres `https://generativelanguage.googleapis.com/v1beta/openai`).

## Prompt'lar

Ajanın LLM'e gönderdiği bütün prompt'lar kodun içinde değil, [prompts/ai-agent](prompts/ai-agent) klasöründedir. Ajan çalışırken dosyayı okur, ön bilgi (`---`) bölümünü atar, `{{yerTutucu}}` alanlarını doldurur. Prompt'u değiştirmek için Java koduna dokunmak gerekmez; yer tutucu eksik ya da fazla olursa `PromptFileTest` birim testi pipeline'ı Unit Test aşamasında durdurur.

| Dosya | Adım | Yer tutucular |
|---|---|---|
| `system-message.md` | Her istekte sistem mesajı | — |
| `coverage-analysis.md` | 1. Gereksinim kapsam analizi | `testiOlmayanlar`, `gereksinimler`, `matris` |
| `scenario-generation.md` | 2. Test senaryosu üretimi | `senaryoSayisi`, `oncelikliGereksinimler`, `gereksinimBelgesi`, `testVerisi` |
| `scenario-review.md` | 3. Farklı çıkan senaryoların değerlendirmesi | `senaryolar`, `adresler`, `testVerisi` |
| `bug-recheck.md` | 4. Uygulama hatası kararının ikinci kontrolü | `senaryolar`, `gereksinimBelgesi`, `testVerisi` |
| `failure-analysis.md` | Pipeline başarısız olunca hata analizi | `basarisizTestler` |
| `unit-test-generation.md` | Kapsam ajanı: kırmızı satırlar için birim testi | `hedefSinif`, `hedefBasit`, `testSinifi`, `eksikMetotlar`, `gereksinimler`, `kaynakYolu`, `eksikKod`, `tipler` |
| `unit-test-fix.md` | Kapsam ajanı: derlenmeyen ya da başarısız testin düzeltilmesi | `hedefSinif`, `testSinifi`, `hatalar`, `kod`, `kaynakYolu`, `eksikKod`, `tipler` |

## Kapsam ajanı

```mermaid
flowchart TB
    J["JaCoCo raporu<br/>target/site/jacoco/jacoco.xml"] --> G["Kırmızı satırı olan metotlar<br/>en çok eksiği olan 3 sınıf"]
    G --> K["Yalnızca bu metotlar, sınıf başlığı<br/>ve kullandığı tiplerin imzaları"]
    K --> L["LLM · unit-test-generation<br/>JUnit 5 + Mockito testi"]
    L --> D{"Derlendi ve iki kez<br/>üst üste geçti mi?"}
    D -- evet --> S["Kaydet<br/>ai/generated/&lt;Sınıf&gt;AiTest.java<br/>.github/prompts/&lt;Sınıf&gt;AiTest/"]
    D -- hayır --> F["LLM · unit-test-fix<br/>hata çıktısıyla, en fazla 2 kez"]
    F --> D
    S --> N["Sonraki pipeline'da Unit Test<br/>aşamasında çalışır"]
```

1. **Eksikleri bulma:** `CoverageReport` JaCoCo'nun XML raporunu okur. Hiçbir testin çalıştırmadığı satırlar kırmızı (`✗`), dallarının bir kısmı denenmemiş satırlar sarı (`◐`) işaretlenir. En az bir kırmızı satırı olan metotlar hedef olur, en çok kırmızı satırı olan 3 sınıf seçilir.
2. **Az token:** LLM'e sınıfın tamamı gönderilmez. `GapCode` yalnızca sınıf başlığını, sabitleri, kırmızı satırı olan metotları ve bu metotların çağırdığı yardımcı metotları satır numarası ve işaretiyle çıkarır; `TypeSignatures` bu kodda geçen tiplerin imzalarını ekler. Örneğin 184 satırlık `TicketService` için yaklaşık 90 satır gider. Gereksinim listesi de yalnızca o modülün gereksinimleridir.
3. **Doğrulama:** `GeneratedTestRunner` LLM'in yazdığı testi derler ve iki kez üst üste çalıştırır. Derlenmezse ya da başarısız olursa hata çıktısı LLM'e geri verilir, en fazla iki düzeltme istenir.
4. **Kaydetme:** Geçen test `src/test/java/com/eventify/ai/generated/` klasörüne, her test metodunun prompt'u `.github/prompts/<TestSınıfı>/` klasörüne yazılır. Adı `Test` ile bittiği için sonraki pipeline'ın Unit Test aşamasında diğer birim testleriyle birlikte çalışır ve JaCoCo kapsamını artırır.

## Test ajanının adımları

```mermaid
flowchart TB
    T["Test verisi kur<br/>6 rol, etkinlikler, biletler, bildirimler"] --> M["İzlenebilirlik matrisi<br/>@Tag etiketlerinden"]
    M --> A1["1 · Kapsam analizi<br/>TESTLI / ZAYIF / EKSIK"]
    A1 --> A2["2 · Senaryo üretimi<br/>4-12 HTTP senaryosu"]
    A2 --> R["Her senaryodan önce H2 anlık görüntüsü geri yüklenir,<br/>rolle giriş yapılır, istek gönderilir"]
    R --> C{"Beklenen = gerçek?"}
    C -- evet --> OK["Geçti"]
    C -- hayır --> A3["3 · Değerlendirme<br/>adres tablosu satırı + kanıt"]
    A3 -- beklenti hatası --> BH["Beklenti hatalı"]
    A3 -- uygulama hatası --> A4["4 · İkinci kontrol<br/>belgeden birebir cümle"]
    A4 -- cümle belgede var --> BH
    A4 -- cümle yok --> UH["Uygulama hatası<br/>kritikse pipeline durur"]
```

1. **Kapsam analizi:** Testi olmayan gereksinimler LLM'e sorulmadan **Eksik** sayılır. Diğerleri için kabul kriterleri test adlarıyla karşılaştırılır.
2. **Senaryo üretimi:** Senaryo sayısı LLM'in kalan cevap payına göre 4 ile 12 arasında seçilir. Eksik ve zayıf gereksinimlere, rol yetkilerine, sınır değerlere, CSRF'e ve başkasının kaydına erişime öncelik verilir.
3. **Değerlendirme:** Farklı çıkan her senaryo için ajan, isteğin adres tablosundaki satırını kendisi bulup LLM'e verir. LLM karar vermeden önce kanıtları yazar.
4. **İkinci kontrol:** Uygulama hatası kararı, gerçek sonucu doğru kılan ve durum kodunu içeren bir cümle gereksinim belgesinde birebir bulunursa beklenti hatasına çevrilir. Uydurulan cümle kabul edilmez.

## Dayanıklılık

- Cevap payı prompt uzunluğuna ve sağlayıcının dakikalık token sınırına göre hesaplanır.
- 429, 5xx, bozuk JSON ve bağlantı kopması durumunda istek bekleyip yeniden gönderilir (en fazla 4 deneme).
- LLM kayıtları ajan hata verse bile yazılır.

## Çıktılar

`target/ai-agent/` klasörüne yazılır ve Jenkins build'ine eklenir:

| Dosya | İçerik |
|---|---|
| `ai-test-raporu.md` | Gereksinim kapsamı, üretilen senaryolar, sonuçları ve kararları |
| `llm-kayitlari.md` | Gönderilen sistem mesajı, prompt'lar, cevaplar ve süreleri |
| `hata-analizi.md` | Pipeline başarısız olduğunda hata analizi |
| `kapsam-raporu.md` | Kapsam ajanı: kırmızı satırı olan sınıflar, seçilen hedefler, gönderilen kod ve prompt boyutu, sonuçlar |
| `kapsam-llm-kayitlari.md` | Kapsam ajanının prompt'ları ve LLM cevapları |
| `yeni-testler/` | Kapsam ajanının eklediği test sınıfları ve prompt'larının kopyası |

## İlgili prompt'lar

- [prompts/12-ai-test-agent.md](prompts/12-ai-test-agent.md)
- [prompts/13-ai-coverage-agent.md](prompts/13-ai-coverage-agent.md)
