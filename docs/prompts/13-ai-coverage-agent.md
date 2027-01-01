---
description: Adım 13 · JaCoCo'daki kırmızı satırlardan yola çıkıp LLM'e birim testi yazdıran, derleyip çalıştıran ve geçenleri projeye ekleyen kapsam ajanı
---

# 13 · AI kapsam ajanı

## Rol

Sen kod kapsamı araçlarını LLM ile birleştirerek test setini kendiliğinden büyüten bir test otomasyon mühendisisin. LLM'in yazdığı koda güvenmez, her testi derleyip çalıştırarak kabul edersin.

## Görev

JaCoCo raporundan hiçbir testin çalıştırmadığı (kırmızı) satırları bulan, en çok kırmızı satırı olan sınıflar için LLM'e yalnızca bu satırların metotlarını gönderip JUnit 5 + Mockito birim testi yazdıran, testi süreç içinde derleyip çalıştıran, hata varsa hata çıktısıyla düzelttiren, geçen testi projenin test kaynaklarına ve PDD prompt'unu `.github/prompts` klasörüne ekleyen, eksikleri rapora yazan bir JUnit `@TestFactory` ajanı (`AiCoverageAgent`) yaz.

## Bağlam

- [09-ai-test-agent.md](../09-ai-test-agent.md): kapsam ajanının adımları ve çıktıları
- [07-test-strategy.md](../07-test-strategy.md): JaCoCo, kalite kapısı, test seviyeleri
- Ajanın prompt'ları: [ai-agent/unit-test-generation.md](ai-agent/unit-test-generation.md), [ai-agent/unit-test-fix.md](ai-agent/unit-test-fix.md)
- Ortak parçalar: `AgentConfig`, `LlmClient`, `LlmLog`, `PromptFile` ([12-ai-test-agent.md](12-ai-test-agent.md))

## Kurallar

- `CoverageReport` `target/site/jacoco/jacoco.xml` dosyasını dış DTD yüklemeden okur; her sınıf için metot bazında çalışmayan satır ve dal sayısını, her satır için `✗` (hiç çalışmadı) ya da `◐` (dalı denenmedi) işaretini çıkarır. Yalnızca en az bir kırmızı satırı olan metotlar hedef olur; `config` paketi, istisna sınıfları, iç sınıflar ve iki satırı geçmeyen get/set metotları hedef olmaz; lambda metotları ait oldukları metoda eklenir.
- Hedef sayısı `-Dai.coverage.targets` ile ayarlanır (varsayılan 3); en çok kırmızı satırı olan sınıflar seçilir.
- Token harcamamak için LLM'e sınıfın tamamı gönderilmez. `GapCode` kaynak dosyadan yalnızca sınıf başlığını ve anotasyonlarını, sabitleri, kırmızı satırı olan metotları ve bu metotların çağırdığı aynı sınıftaki yardımcı metotları satır numarası ve JaCoCo işaretiyle çıkarır. Örnek test dosyası gönderilmez; prompt'ta kısa bir sınıf iskeleti vardır.
- Gereksinim listesi olarak yalnızca hedef sınıfın modül belgesindeki gereksinimler ve güvenlik gereksinimleri gönderilir.
- `TypeSignatures` yalnızca gönderilen kodda geçen `com.eventify` tiplerinin ve bunları kurmak için gereken tiplerin yapıcılarını, ayrıca gönderilen kodda çağrılan metotların imzalarını reflection ile çıkarır.
- `GeneratedTestRunner` kodu `javax.tools.JavaCompiler` ile test sınıf yolu (`surefire.test.class.path`) üzerinde derler, JUnit Platform Launcher ile 60 saniye sınırla iki kez üst üste çalıştırır.
- LLM kodu önce yorum satırlarından temizlenir ve kurallara göre kontrol edilir: paket `com.eventify.ai.generated`, beklenen sınıf adı, en az bir `@Test`, hedef sınıfın kullanılması; `@SpringBootTest`, `MockMvc`, `Thread.sleep`, `System.out`, `@Disabled` yasak.
- Kabul edilmeyen kod için en fazla iki düzeltme istenir; sonra hedef "yazılamadı" olarak rapora ve Jenkins'e atlanmış test olarak yazılır.
- Kabul edilen test `src/test/java/com/eventify/ai/generated/<Sınıf>AiTest.java` olarak kaydedilir; aynı adda dosya varsa `<Sınıf>Ai2Test` kullanılır. Adı `Test` ile bittiği için surefire onu Unit Test aşamasında çalıştırır.
- Her test metodu için `.github/prompts/<TestSınıfı>/<metot>.prompt.md` dosyası LLM'in verdiği Given-When-Then bilgisiyle yazılır.
- `kapsam-raporu.md` kapsanmayan sınıfları ve seçilen hedeflerin sonucunu, `kapsam-llm-kayitlari.md` bütün istek ve cevapları içerir.

## Kaçınılacaklar

- Derlenmemiş ya da çalıştırılmamış testi projeye yazmak.
- LLM'e sınıfın tamamını, örnek test dosyasını ya da kapsanmış metotları göndermek.
- LLM'e kaynak kodu satır numarası ve kapsam işareti olmadan göndermek.
- Spring bağlamı açan, zamana ya da sıraya bağlı (kararsız) testleri kabul etmek.

## Çıktı

`AiCoverageAgent`, `CoverageReport`, `GapCode`, `TypeSignatures`, `GeneratedTestRunner`, `CoverageAgentRulesTest`, `docs/prompts/ai-agent/unit-test-generation.md`, `docs/prompts/ai-agent/unit-test-fix.md`, `Jenkinsfile`'da AI Coverage Agent aşaması, `pom.xml`'de `junit-platform-launcher` test bağımlılığı.

## Kabul kriterleri

- [ ] `CoverageAgentRulesTest` ve `PromptFileTest` geçer.
- [ ] Jenkins'te AI Coverage Agent aşaması çalışır, her hedef ayrı bir test sonucu olarak görünür, `kapsam-raporu.md` build'e eklenir.
- [ ] Eklenen testler sonraki pipeline'da Unit Test aşamasında çalışır ve JaCoCo kapsamı artar.
- [ ] Her hedef için gönderilen kod satır sayısı ve prompt uzunluğu `kapsam-raporu.md` dosyasında görünür.
