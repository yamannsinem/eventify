# 09 · AI test ajanı

Ajan `src/test/java/com/eventify/ai` paketindedir ve Jenkins'te E2E ve Coverage aşamalarından sonra, deploy'dan önce çalışır. OpenAI uyumlu bir LLM API'siyle konuşur; anahtar ve adres `.env` dosyasından (`LLM_API_KEY`, `LLM_BASE_URL`, `LLM_MODEL`) ya da Jenkins kimlik bilgisinden gelir.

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

## Adımlar

```mermaid
flowchart TB
    T["Test verisi kur<br/>6 rol, etkinlikler, biletler, kuponlar"] --> M["İzlenebilirlik matrisi<br/>@Tag etiketlerinden"]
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

## İlgili prompt

[prompts/16-ai-test-agent.md](prompts/16-ai-test-agent.md)
