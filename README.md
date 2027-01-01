<div align="center">

# 🎟️ eventify

**Etkinlik, bilet satış ve sanatçı/kategori takip platformu**

*Jenkins CI/CD ve LLM tabanlı AI Test Ajanları ile uçtan uca test edilen bir Spring Boot uygulaması*

<br/>

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![Jenkins](https://img.shields.io/badge/Jenkins-D24939?style=for-the-badge&logo=jenkins&logoColor=white)
![LLM API](https://img.shields.io/badge/LLM-Groq_API-F55036?style=for-the-badge)

</div>

> [!NOTE]
> **YDG – Yazılım Doğrulama ve Geçerleme** dersi dönem sonu projesidir. 🚧 Geliştirme aşamasındadır.

## 📖 Hakkında

eventify; kullanıcıların etkinlik arayıp koltuk seçerek bilet alabildiği, kuponla indirim kullanabildiği, katıldığı etkinliği puanlayabildiği, sevdikleri sanatçı ve kategorileri takip edip yeni etkinliklerden haberdar olabildiği bir platformdur. Organizatörler kendi etkinliklerini yönetir, adminler ise tüm sistemi yönetir.

Projenin asıl odağı, bu uygulamayı her commit'te **otomatik testlerden geçiren** ve hata varsa **deploy'u durduran** bir CI/CD altyapısı kurmaktır.

## 📚 Dokümantasyon ve PDD

Proje **PDD (Prompt Driven Development)** yaklaşımıyla yürütülür. Dokümantasyon katmanlıdır; her katman bir üstündekine bağlanır ve bir gereksinimden koda ve teste iki yönlü gidilebilir. Ayrıntı: [`docs/README.md`](docs/README.md)

| Katman | Yer | İçerik |
|---|---|---|
| 1 · Proje | [`docs/01`–`09`](docs/README.md) | Genel bakış, gereksinimler, mimari, veritabanı, arayüz, güvenlik, test stratejisi, pipeline, AI ajanı |
| 2 · Modül | [`docs/modules/`](docs/modules) | Her modülün gereksinimleri, iş kuralları, adresleri, sınıfları ve testleri |
| 3 · Geliştirme prompt'u | [`docs/prompts/`](docs/prompts) | Projeyi sırayla kuran 16 prompt; AI ajanının çalışırken kullandığı prompt'lar [`docs/prompts/ai-agent/`](docs/prompts/ai-agent) |
| 4 · Test prompt'u | [`.github/prompts/`](.github/prompts) | Her test metodu için `<TestSınıfı>/<testMetodu>.prompt.md` |

Bütün prompt'lar aynı bölümlerden oluşur: Rol, Görev, Bağlam, Senaryo (Given-When-Then, test prompt'larında), Kurallar, Kaçınılacaklar, Çıktı, Kabul kriterleri.

## 👥 Roller

| Rol | Yetkiler |
|---|---|
| 👑 **ADMIN** | Kullanıcı ve rol yönetimi, kategori ve kupon yönetimi, iletişim mesajları, tüm etkinlikleri görme ve silme, tüm satış raporları, yorum silme, işlem kaydı |
| 🎤 **ORGANIZER** | Kendi etkinliklerini oluşturma, düzenleme ve silme, sanatçı ve mekan ekleme, kendi satış raporu |
| 🎫 **USER** | Koltuk seçme, kuponla bilet satın alma ve iptal etme, Biletlerim, Siparişlerim, katıldığı etkinliği değerlendirme, sanatçı/kategori takibi |
| 👀 **Ziyaretçi** | Giriş yapmadan etkinlikleri arayabilir ve görüntüleyebilir. |

Roller birbirinden ayrıdır: organizatör paneline yalnızca organizatör, admin paneline yalnızca admin girer. Bilet yalnızca müşteri hesabıyla alınır. Menüler ve sayfalardaki butonlar da role göre değişir.

> Yetkisiz istekler `403`, oturumsuz istekler giriş sayfasına yönlendirme ile sonuçlanır.

## 🧩 Modüller

| Modül | Özellikler |
|---|---|
| 🔑 **Kullanıcı & Kimlik** | Kayıt, giriş/çıkış, profil, şifre değiştirme, kullanıcı yönetimi |
| 🎪 **Etkinlik & Katalog** | Etkinlik yönetimi, kategori, sanatçı, mekan/koltuk planı, arama |
| 💺 **Bilet & Rezervasyon** | Koltuk seçimi, 10 dk geçici ayırma, satın alma, iptal/iade, biletlerim |
| 🔔 **Takip & Bildirim** | Sanatçı takibi, kategori takibi, bildirimler, favoriler, kişisel akış |
| 🧾 **Sipariş & Ödeme** | Sipariş ve ödeme kaydı, indirim kuponu, kısmi ve tam iade, Siparişlerim, admin kupon yönetimi |
| ⭐ **Değerlendirme** | Katılınan etkinliğe 1-5 puan ve yorum, ortalama puan, yorum silme |
| 📜 **İşlem Kaydı** | Admin işlemlerinin (rol, kilit, silme, kupon) kaydı ve türe göre süzme |

## 🗄️ Veritabanı

PostgreSQL üzerinde **16 tablo** vardır. Tablolar JPA varlıklarından oluşturulur.

| Alan | Tablolar |
|---|---|
| Kullanıcı | `users` |
| Katalog | `categories`, `artists`, `venues`, `events` |
| Bilet ve ödeme | `tickets`, `orders`, `payments`, `coupons` |
| Takip | `artist_follows`, `category_follows`, `favorites`, `notifications` |
| Değerlendirme | `reviews` |
| Destek ve yönetim | `contact_messages`, `audit_logs` |

```mermaid
erDiagram
    USERS ||--o{ EVENTS : "organizatör"
    CATEGORIES ||--o{ EVENTS : "kategori"
    ARTISTS ||--o{ EVENTS : "sanatçı"
    VENUES ||--o{ EVENTS : "mekan"
    USERS ||--o{ TICKETS : "sahibi"
    EVENTS ||--o{ TICKETS : "koltuk"
    USERS ||--o{ ORDERS : "müşteri"
    EVENTS ||--o{ ORDERS : "etkinlik"
    ORDERS ||--|{ TICKETS : "içerir"
    ORDERS ||--|| PAYMENTS : "ödeme"
    COUPONS |o--o{ ORDERS : "indirim"
    USERS ||--o{ REVIEWS : "yazar"
    EVENTS ||--o{ REVIEWS : "puan"
    USERS ||--o{ ARTIST_FOLLOWS : "takipçi"
    ARTISTS ||--o{ ARTIST_FOLLOWS : "takip"
    USERS ||--o{ CATEGORY_FOLLOWS : "takipçi"
    CATEGORIES ||--o{ CATEGORY_FOLLOWS : "takip"
    USERS ||--o{ FAVORITES : "sahibi"
    EVENTS ||--o{ FAVORITES : "favori"
    USERS ||--o{ NOTIFICATIONS : "alıcı"
    EVENTS ||--o{ NOTIFICATIONS : "etkinlik"
    USERS ||--o{ AUDIT_LOGS : "admin"
```

`contact_messages` tablosu iletişim formundan gelen mesajları tutar, diğer tablolara bağlı değildir.

## 🎫 Bilet kuralları

- Bilet yalnızca müşteri (USER) hesabıyla alınır, organizatör ve admin hesapları bilet alamaz.
- Tek seferde en az 1, en fazla 4 koltuk seçilir.
- Seçilen koltuklar 10 dakika boyunca müşteri adına ayrılır. Süre dolarsa koltuklar tekrar satışa açılır.
- Aynı koltuk iki kişiye satılamaz. Servis kontrolünün yanında veritabanında da tekil (unique) kısıt vardır.
- Ödeme demo amaçlıdır, kart bilgisi istenmez.
- Bilet, etkinliğe 24 saatten fazla varken iptal edilebilir. İptal edilen koltuk yeniden satışa açılır.
- Bileti satılmış etkinlik silinemez.

## 🔔 Takip kuralları

- Sanatçı ve kategori takibi, favoriler ve bildirimler yalnızca müşteri (USER) hesabına açıktır.
- Organizatör yeni etkinlik oluşturunca o sanatçının ve kategorinin takipçilerine bildirim gider. İkisini birden takip eden müşteri tek bildirim alır.
- Okunmamış bildirim sayısı üst menüdeki zilde görünür. Bildirim açılınca okundu olur ve etkinlik sayfasına gidilir.
- "Senin için" sayfası takip edilen sanatçı ve kategorilerin yalnızca yaklaşan etkinliklerini listeler.
- Etkinlik silinince ona ait bildirimler ve favoriler de silinir.

## 🧾 Sipariş, kupon ve değerlendirme kuralları

- Her ödeme bir sipariş ve tekil `PAY-` referanslı bir ödeme kaydı oluşturur. Siparişte ara toplam, indirim ve ödenen tutar ayrı tutulur.
- Kupon ödeme sayfasında yazılır, büyük küçük harf ayırmaz. İndirim her biletin fiyatından yüzde olarak düşülür ve tam liraya aşağı yuvarlanır.
- Kapalı, süresi dolmuş veya kullanım hakkı bitmiş kupon reddedilir, ödeme yapılmaz ve koltuklar ayrılmış kalır. Ücretsiz siparişte kupon kullanılmaz.
- Bilet iptal edilince o biletin indirimli tutarı iade edilir. Siparişte iptal edilmemiş bilet kaldıysa ödeme "Kısmi iade", hepsi iptal edildiyse "İade edildi" olur.
- Admin kupon oluşturur (kod 4-20 harf veya rakam, %1-90 indirim, 1-1000 kullanım hakkı), kapatır ve yeniden açar.
- Etkinlik başladıktan sonra o etkinliğe aktif bileti olan müşteri 1-5 puan ve en fazla 500 karakter yorum bırakır. Her müşteri bir etkinliği bir kez değerlendirir.
- Müşteri kendi yorumunu, admin her yorumu silebilir. Adminin başkasının yorumunu silmesi işlem kaydına yazılır.
- Rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme ve kupon işlemleri admin işlem kaydına yazılır. Kayıtlar arayüzden silinemez.

## 🔌 REST API

Etkinlik bilgileri JSON olarak da sunulur, giriş gerektirmez.

| İstek | Açıklama |
|---|---|
| `GET /api/events` | Yaklaşan etkinlikler. `q`, `category`, `city`, `when` (`today`, `tomorrow`, `weekend`) ve `free=true` ile filtrelenebilir. |
| `GET /api/events/{id}` | Tek bir etkinlik. Etkinlik yoksa `404` döner. |

## 🔄 CI/CD Pipeline
```mermaid
flowchart LR
    A["📝 Commit"] --> B["🔨 Build"]
    B --> C["🧪 Unit Test"]
    C --> D["🔗 Integration Test"]
    D --> E["🌐 E2E Test"]
    E --> K["📊 Coverage (JaCoCo)"]
    K --> F["🤖 AI Agent Test"]
    F --> G["🚀 Local Deploy"]

    B -. hata .-> X["⛔ Deploy YOK"]
    C -. hata .-> X
    D -. hata .-> X
    E -. hata .-> X
    K -. hata .-> X
    F -. hata .-> X

    style G fill:#2ea44f,color:#fff
    style X fill:#d73a49,color:#fff
```

## 🧪 Testler

| Seviye | Araç | Neyi test eder | Dosya adı |
|---|---|---|---|
| **Unit** | JUnit 5, Mockito | Service sınıfları ve iş kuralları | `*Test.java` |
| **Integration** | Spring Boot Test, MockMvc, H2 | Katmanlar ve veritabanı birlikte, rol bazlı erişim | `*IT.java` |
| **E2E** | Selenium (görünmez Chrome) | Her rol için baştan sona kullanıcı senaryoları, her sayfa en az bir testte açılır | `*E2E.java` |
| **AI** | LLM API (Groq) | Gereksinim kapsamı, LLM'in ürettiği senaryolar | `ai/AiTestAgent.java` |

### E2E sayfa kapsamı

E2E testleri çalışırken her istek sunucu tarafında kaydedilir (`PageVisitRecorder`). En son çalışan `PageCoverageE2E`, uygulamadaki bütün sayfa adreslerini Spring'den alır ve E2E testlerinde hiç açılmamış sayfa kalırsa başarısız olur. Yeni bir sayfa eklenip E2E testi yazılmazsa pipeline durur. Sonuç `target/e2e-sayfa-kapsami.md` dosyasına yazılır.

| Rol | Akış | Test |
|---|---|---|
| Ziyaretçi | Arama, etkinlik ve sanatçı sayfası, kayıt, giriş, iletişim formu, destek sayfası | `EventJourneyE2E`, `AuthJourneyE2E`, `SupportJourneyE2E` |
| Müşteri | Koltuk seçme, ödeme, kupon, Siparişlerim, iptal ve iade, değerlendirme, takip, favori, bildirim, şifre değiştirme | `TicketJourneyE2E`, `OrderJourneyE2E`, `ReviewJourneyE2E`, `FollowJourneyE2E`, `AccountJourneyE2E` |
| Organizatör | Etkinlik oluşturma ve düzenleme, sanatçı ve mekan ekleme, satışlar | `EventJourneyE2E`, `OrganizerJourneyE2E` |
| Admin | Kullanıcı kilitleme, mesajlar, kategoriler, tüm etkinlikler, satışlar, kuponlar, işlem kaydı, yorum silme | `AdminJourneyE2E`, `AdminManagementJourneyE2E`, `ReviewJourneyE2E`, `SupportJourneyE2E` |

### Kod kapsamı (JaCoCo)

Birim, entegrasyon ve E2E testleri çalışırken JaCoCo hangi satırların ve dalların (if/else) çalıştığını ölçer. Üç test seviyesi aynı ölçüm dosyasına (`target/jacoco.exec`) yazar, rapor hepsini birlikte gösterir. Uygulamayı açarken örnek veri yükleyen sınıflar (`DataInitializer`, `Demo*Initializer`) ve `main` sınıfı testlerde çalışmadığı için ölçüme katılmaz.

- Rapor: `./mvnw verify` sonrasında `target/site/jacoco/index.html`
- Kalite kapısı: satır kapsamı en az **%80**, dal kapsamı en az **%70**. Altına düşerse Jenkins'teki Coverage aşaması başarısız olur ve deploy yapılmaz. Kapıyı elle denemek için: `./mvnw jacoco:check@kapsam-esigi`

Hangi rolün hangi sayfaya girebileceği `src/test/resources/yetki-matrisi.csv` dosyasında tablo olarak durur, parametrik bir test bu tabloyu satır satır kontrol eder.

### Gereksinim izlenebilirliği

Her test, doğruladığı gereksinimin kodunu JUnit `@Tag` etiketiyle taşır. Örneğin kayıt testi `@Tag("F-01")` ve `@Tag("G-01")` etiketlerine sahiptir. Böylece gereksinimlerle testler arasında bir izlenebilirlik matrisi oluşur:

- Bir gereksinimin bütün testleri tek komutla çalıştırılabilir: `./mvnw verify '-Dgroups=F-11'`
- AI ajanı bu matrisi koddan okur. Hiç testi olmayan gereksinimi LLM'e sormadan, her çalıştırmada kesin olarak **Eksik** sayar ve Jenkins'te o gereksinimin kapsam testi atlanmış (skipped) olarak görünür.

## 🤖 AI Test Ajanı

Jenkins'te E2E testlerinden sonra, deploy'dan önce çalışır (`src/test/java/com/eventify/ai`). LLM olarak varsayılan **Groq API** (`openai/gpt-oss-120b`) kullanılır; `LLM_BASE_URL` ve `LLM_MODEL` ile yerel **Ollama** veya başka bir OpenAI uyumlu servis seçilebilir.

Ajan kendi test verisini (kullanıcılar, etkinlikler, satılmış biletler, takipler) oluşturur ve uygulamayı ayağa kaldırır, sonra şu adımlarla çalışır:

1. **Gereksinim analizi:** Testlerdeki `@Tag` etiketlerinden izlenebilirlik matrisini çıkarır. Testi olmayan gereksinimler kesin olarak eksik sayılır. Testi olan her gereksinim için [`docs/02-functional-requirements.md`](docs/02-functional-requirements.md)'deki kabul kriterleri ile o gereksinimin test adlarını LLM'e verir, kriterlerin hepsinin mi yoksa bir kısmının mı test edildiğini (testli veya zayıf) sorar.
2. **Senaryo üretimi ve çalıştırma:** Eksik görülen konulara öncelik veren 12 senaryo ürettirir (rol yetkileri, sınır değerler, CSRF, başkasının kaydına erişim). Her senaryoyu çalışan uygulamaya gerçek HTTP isteği olarak gönderir ve beklenen sonuçla karşılaştırır. Senaryolar birbirini etkilemesin diye her senaryodan önce test verisi ilk haline döndürülür (H2 veritabanının anlık görüntüsü geri yüklenir).
3. **Değerlendirme:** Farklı çıkan sonuçları LLM'e geri verir, sonucun uygulama hatası mı yoksa senaryodaki beklentinin hatası mı olduğunu sorar. LLM karar vermeden önce kanıtları yazar: isteği hangi rol gönderdi, kayıt kime ait, adres tablosu ne bekliyor. İsteğin adres tablosundaki satırını LLM'e ajan kendisi bulup verir, böylece LLM yanlış satıra bakarak karar veremez.
4. **İkinci kontrol:** LLM bir sonuca uygulama hatası derse karar yeniden sorulur. LLM, gerçek sonucu doğru kılan bir cümleyi gereksinim belgesinden birebir kopyalarsa ve ajan bu cümlenin belgede gerçekten geçtiğini doğrularsa karar beklenti hatasına çevrilir. Uydurulan cümle ve gerçek sonucun durum kodunu (örneğin `302`) içermeyen cümle kabul edilmez.

Kritik bir senaryoda uygulama hatası bulunursa aşama başarısız olur ve **deploy yapılmaz**. Senaryolar Jenkins'in test sonuçlarında tek tek görünür.

Groq'un ücretsiz planında bu model için dakikada 8.000 token sınırı vardır. Bu yüzden her istekte cevap payı prompt'un uzunluğuna göre hesaplanır, prompt ile cevabın toplamı bu sınırın altında kalır. Senaryo üretimi düşük, değerlendirme adımları orta akıl yürütme seviyesiyle (`reasoning_effort`) çağrılır. Sınıra takılan istek Groq'un bildirdiği süre kadar bekleyip, JSON'u bozuk gelen cevap da kısa bir beklemeden sonra tekrar gönderilir. LLM kayıtları ajan hata verse bile `llm-kayitlari.md` dosyasına yazılır.

Ajanın LLM'e gönderdiği sistem mesajı ve dört adımın prompt'ları Java kodunda değil, [`docs/prompts/ai-agent/`](docs/prompts/ai-agent) klasöründeki dosyalardadır. Ajan dosyayı okuyup `{{yerTutucu}}` alanlarını doldurur; `PromptFileTest` her dosyanın eksiksiz doldurulabildiğini birim testi olarak kontrol eder.

Pipeline herhangi bir aşamada başarısız olursa `AiLogAnalyzer` başarısız test raporlarını LLM'e okutur, olası nedeni ve düzeltme önerisini yazar.

Her çalışmada `target/ai-agent/` klasörüne şu dosyalar yazılır ve Jenkins'te build'e eklenir:

| Dosya | İçerik |
|---|---|
| `ai-test-raporu.md` | İzlenebilirlik matrisine göre gereksinim kapsamı, üretilen senaryolar ve sonuçları |
| `llm-kayitlari.md` | LLM'e gönderilen bütün promptlar ve modelin cevapları |
| `hata-analizi.md` | Pipeline başarısız olduğunda hata analizi |

## ⚙️ Kurulum

Gerekenler: Java 21, PostgreSQL, Google Chrome (Selenium testleri için).

```bash
git clone https://github.com/yamannsinem/eventify.git
cd eventify
cp .env.example .env
./mvnw spring-boot:run
```

`.env` dosyasına veritabanı bilgileri ve demo kullanıcı şifreleri yazılır, uygulama `http://localhost:8080` adresinde açılır. `.env` dosyası `.gitignore` içindedir, şifreler repoya yazılmaz. Windows'ta `./mvnw` yerine `.\mvnw.cmd` kullanılır.

| Komut | Ne yapar |
|---|---|
| `./mvnw verify` | Unit ve entegrasyon testleri |
| `./mvnw verify -DskipUnitTests=true '-Dit.test=*E2E'` | Selenium testleri |

AI ajanını yerelde çalıştırmak için `.env` dosyasına `LLM_API_KEY` eklenir. Anahtar yoksa ajan atlanır, anahtar repoya yazılmaz.

| Komut | Ne yapar |
|---|---|
| `./mvnw verify -DskipUnitTests=true '-Dit.test=AiTestAgent'` | AI test ajanı, rapor `target/ai-agent/ai-test-raporu.md` dosyasına yazılır |

## 🏗️ Jenkins

Jenkins aynı bilgisayarda çalışır. GitHub'a push yapılınca GitHub webhook ile Jenkins'e haber verir ve build hemen başlar. Jenkins bilgisayarda (`localhost:8081`) çalıştığı için GitHub'ın ona ulaşabilmesi için ngrok tüneli kullanılır. Tünel kapalıysa Jenkins repoyu yedek olarak 5 dakikada bir kendisi kontrol eder (Poll SCM). Yeni bir commit görünce `Jenkinsfile`'daki aşamaları sırayla çalıştırır. Bir aşama başarısız olursa sonraki aşamalara geçilmez, eski sürüm çalışmaya devam eder.

| Aşama | Ne yapar |
|---|---|
| Checkout | Kodu GitHub'dan çeker |
| Build | Projeyi derler |
| Unit Test | Birim testlerini çalıştırır, sonuçları raporlar |
| Integration Test | Entegrasyon testlerini çalıştırır, sonuçları raporlar |
| E2E Test | Selenium testlerini çalıştırır, sonuçları ve sayfa kapsamı raporunu build'e ekler |
| Coverage | Üç test seviyesinin JaCoCo kapsamını tek raporda toplar, raporu build'e ekler, kapsam eşiğin altındaysa pipeline'ı durdurur |
| AI Agent Test | AI test ajanını çalıştırır, raporu ve LLM kayıtlarını build'e ekler. Groq anahtarı Jenkins'te `groq-api-key` adlı Secret text olarak saklanır |
| Deploy | Eski sürümü durdurur, yeni jar'ı `C:/eventify-deploy` klasörüne kopyalayıp 8090 portunda başlatır |
| Deploy Kontrol | `/actuator/health` adresi `UP` dönene kadar bekler, 60 saniyede açılmazsa pipeline başarısız olur |

Pipeline 60 dakikadan uzun sürerse (örneğin bilgisayar uykuya geçip tarayıcı bağlantısı koparsa) Jenkins onu kendiliğinden durdurur.

### GitHub webhook ve ngrok

1. ngrok kurulur ve hesabın authtoken'ı kaydedilir (`ngrok config add-authtoken ...`).
2. Dışarıdan yalnızca webhook isteğinin geçmesi için bir kural dosyası yazılır. Jenkins'in diğer sayfaları internete açılmaz, `404` döner:

   ```yaml
   on_http_request:
     - name: Yalnizca GitHub webhook
       expressions:
         - "!(req.method == 'POST' && req.url.path == '/github-webhook/')"
       actions:
         - type: deny
           config:
             status_code: 404
   ```

3. Tünel açılır: `ngrok http 8081 --traffic-policy-file C:\ngrok\webhook-politika.yml`. Ücretsiz planda adres hesaba sabittir, yeniden açınca değişmez.
4. GitHub'da repo ayarlarına webhook eklenir: adres `https://<ngrok-adresi>/github-webhook/`, içerik türü `application/json`, yalnızca push olayı.
5. Jenkins'te GitHub eklentisi kuruludur, `Jenkinsfile`'daki `githubPush()` tetikleyicisi haberi alınca build'i başlatır.

GitHub webhook'u eklerken gönderdiği deneme isteği (`ping`) Türkçe Windows'ta `400` dönebilir: olay adı büyük harfe çevrilince "PİNG" oluyor. `push` olayları bundan etkilenmez.

## 🗺️ Yol Haritası

- [x] Proje planı ve README
- [x] Kullanıcı & Kimlik modülü, Spring Security
- [x] Destek ve iletişim sayfaları
- [x] Unit ve Integration testleri
- [x] Selenium E2E testleri
- [x] Her sayfayı kapsayan rol bazlı E2E akışları ve testsiz sayfa kontrolü
- [x] Jenkins pipeline ve Local Deploy
- [x] Etkinlik & Katalog modülü ve REST API
- [x] Bilet & Rezervasyon modülü ve satış raporu
- [x] Takip & Bildirim modülü
- [x] Sipariş, ödeme, kupon, değerlendirme ve işlem kaydı (16 tablo)
- [x] AI Test Ajanı ve hata analizi
- [x] JaCoCo kod kapsamı ve kalite kapısı
- [x] PDD: katmanlı dokümantasyon, geliştirme ve test prompt'ları
- [ ] Ayrı fonksiyonel ve güvenlik ajanları (bonus)

---

<div align="center">

Geliştirici: **Sinem Yaman** · YDG Dönem Sonu Projesi

</div>
