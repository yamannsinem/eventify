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
![LLM API](https://img.shields.io/badge/LLM-Gemini_API-4285F4?style=for-the-badge&logo=googlegemini&logoColor=white)

</div>

> [!NOTE]
> **YDG – Yazılım Doğrulama ve Geçerleme** dersi dönem sonu projesidir. 🚧 Geliştirme aşamasındadır.

## 📖 Hakkında

eventify; kullanıcıların etkinlik arayıp koltuk seçerek bilet alabildiği, sevdikleri sanatçı ve kategorileri takip edip yeni etkinliklerden haberdar olabildiği bir platformdur. Organizatörler kendi etkinliklerini yönetir, adminler ise tüm sistemi yönetir.

Projenin asıl odağı, bu uygulamayı her commit'te **otomatik testlerden geçiren** ve hata varsa **deploy'u durduran** bir CI/CD altyapısı kurmaktır.

## 📚 Dokümantasyon ve PDD

Proje **PDD (Prompt Driven Development)** yaklaşımıyla yürütülür. Dokümantasyon katmanlıdır; her katman bir üstündekine bağlanır ve bir gereksinimden koda ve teste iki yönlü gidilebilir. Ayrıntı: [`docs/README.md`](docs/README.md)

| Katman | Yer | İçerik |
|---|---|---|
| 1 · Proje | [`docs/01`–`09`](docs/README.md) | Genel bakış, gereksinimler, mimari, veritabanı, arayüz, güvenlik, test stratejisi, pipeline, AI ajanı |
| 2 · Modül | [`docs/modules/`](docs/modules) | 4 modül ve destek bölümü: gereksinimler, iş kuralları, adresler, sınıflar, testler |
| 3 · Geliştirme prompt'u | [`docs/prompts/`](docs/prompts) | Projeyi sırayla kuran 13 prompt; AI ajanının çalışırken kullandığı prompt'lar [`docs/prompts/ai-agent/`](docs/prompts/ai-agent) |
| 4 · Test prompt'u | [`.github/prompts/`](.github/prompts) | Her test metodu için `<TestSınıfı>/<testMetodu>.prompt.md` |

Bütün prompt'lar aynı bölümlerden oluşur: Rol, Görev, Bağlam, Senaryo (Given-When-Then, test prompt'larında), Kurallar, Kaçınılacaklar, Çıktı, Kabul kriterleri.

## 👥 Roller

| Rol | Yetkiler |
|---|---|
| 👑 **ADMIN** | Kullanıcı ve rol yönetimi, organizatör başvurularını onaylama ve reddetme, kategori yönetimi, iletişim mesajları, tüm etkinlikleri görme ve silme, tüm satış raporları |
| 🎤 **ORGANIZER** | Kendi etkinliklerini oluşturma, düzenleme ve silme, sanatçı ve mekan ekleme, kendi satış raporu |
| 🎫 **USER** | Koltuk seçme, bilet satın alma ve iptal etme, Biletlerim, sanatçı/kategori takibi, favoriler, bildirimler, organizatör başvurusu |
| 👀 **Ziyaretçi** | Giriş yapmadan etkinlikleri arayabilir ve görüntüleyebilir. |

Roller birbirinden ayrıdır: organizatör paneline yalnızca organizatör, admin paneline yalnızca admin girer. Kayıt olan herkes müşteri olarak başlar; organizatör olmak isteyen müşteri Hesabım sayfasından başvurur, admin onaylayınca hesabı organizatör hesabına dönüşür. Admin rolünü yalnızca başka bir admin verebilir. Bilet yalnızca müşteri hesabıyla alınır. Menüler ve sayfalardaki butonlar da role göre değişir.

> Yetkisiz istekler `403`, oturumsuz istekler giriş sayfasına yönlendirme ile sonuçlanır.

## 🧩 Modüller

| Modül | Gereksinimler | Özellikler |
|---|---|---|
| 🔑 **Kullanıcı ve roller** | F-01 – F-05, F-21, F-22 | Kayıt (KVKK onayıyla), giriş/çıkış, profil fotoğrafı ve telefonla profil, şifre değiştirme, admin kullanıcı yönetimi (rol, kilit), organizatör başvurusu ve onayı, rol bazlı paneller |
| 🎪 **Etkinlik ve katalog** | F-06 – F-10 | Etkinlik arama (etkinlik sayılı şehir listesi, bugünden gelecek aya tarih seçenekleri, tarih aralığı), etkinlik ve sanatçı sayfası, organizatör etkinlik yönetimi, sanatçı, 81 il listesiyle mekan, kategori, REST API |
| 💺 **Bilet ve satış** | F-11 – F-15 | Üç fiyat kategorili koltuk seçimi, 10 dk geçici ayırma, demo ödeme, Biletlerim ve iptal, satış raporu |
| 🔔 **Takip ve bildirim** | F-16 – F-20, F-23 | Sanatçı takibi, kategori takibi, yeni etkinlik bildirimi, favoriler, Senin için akışı, tükenen etkinlik için bekleme listesi |
| 💬 **İletişim ve destek** | D-01 – D-02 | İletişim formu ve onay paneli, admin mesajları, SSS, KVKK aydınlatma metni, Türkçe hata sayfaları |

Toplam 23 fonksiyonel gereksinim, 8 güvenlik gereksinimi (G-01 – G-08) ve 2 destek gereksinimi vardır: [`docs/02-functional-requirements.md`](docs/02-functional-requirements.md)

## 🗄️ Veritabanı

PostgreSQL üzerinde **14 tablo** vardır. Tablolar JPA varlıklarından oluşturulur.

| Modül | Tablolar |
|---|---|
| Kullanıcı | `users`, `user_avatars`, `organizer_applications` |
| Etkinlik ve katalog | `categories`, `artists`, `venues`, `events` |
| Bilet | `tickets` |
| Takip ve bildirim | `artist_follows`, `category_follows`, `favorites`, `notifications`, `waitlist_entries` |
| Destek | `contact_messages` |

```mermaid
erDiagram
    USERS ||--o{ ORGANIZER_APPLICATIONS : "başvuru"
    USERS ||--o| USER_AVATARS : "fotoğraf"
    USERS ||--o{ EVENTS : "organizatör"
    CATEGORIES ||--o{ EVENTS : "kategori"
    ARTISTS ||--o{ EVENTS : "sanatçı"
    VENUES ||--o{ EVENTS : "mekan"
    USERS ||--o{ TICKETS : "sahibi"
    EVENTS ||--o{ TICKETS : "koltuk"
    USERS ||--o{ ARTIST_FOLLOWS : "takipçi"
    ARTISTS ||--o{ ARTIST_FOLLOWS : "takip"
    USERS ||--o{ CATEGORY_FOLLOWS : "takipçi"
    CATEGORIES ||--o{ CATEGORY_FOLLOWS : "takip"
    USERS ||--o{ FAVORITES : "sahibi"
    EVENTS ||--o{ FAVORITES : "favori"
    USERS ||--o{ NOTIFICATIONS : "alıcı"
    EVENTS ||--o{ NOTIFICATIONS : "etkinlik"
    USERS ||--o{ WAITLIST_ENTRIES : "bekleyen"
    EVENTS ||--o{ WAITLIST_ENTRIES : "bekleme"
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

## 🔒 Güvenlik

- Şifreler BCrypt ile saklanır, bütün formlar CSRF anahtarı ister (G-01, G-03).
- Rol yetkileri adres düzeyinde `SecurityConfig` ile verilir, tam matris `yetki-matrisi.csv` dosyasında test edilir (G-02).
- Kullanıcı başkasının biletini, etkinliğini ya da bildirimini değiştiremez; bu kontrol serviste yapılır (G-04).
- Takip ve favori sonrası yalnızca site içi adrese dönülür, dış siteye yönlendiren adres yok sayılır (G-05).
- Aynı e-postayla 5 hatalı girişten sonra o e-posta 15 dakika giriş yapamaz (G-06).
- Admin bir kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde kullanıcının açık oturumu hemen kapanır (G-07).
- Veritabanı şifresi, demo şifreleri ve LLM anahtarı koda yazılmaz; `.env` dosyasında ve Jenkins'in Secret text kimlik bilgisinde durur.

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
    K --> L["🧬 AI Coverage Agent"]
    L --> F["🤖 AI Agent Test"]
    F --> G["🚀 Local Deploy"]

    B -. hata .-> X["⛔ Deploy YOK"]
    C -. hata .-> X
    D -. hata .-> X
    E -. hata .-> X
    K -. hata .-> X
    L -. hata .-> X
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
| **AI** | LLM API (Gemini) | Kırmızı satırlar için yeni birim testleri, gereksinim kapsamı, LLM'in ürettiği senaryolar | `ai/AiCoverageAgent.java`, `ai/AiTestAgent.java` |

Test sayıları: **80 birim**, **55 entegrasyon**, **23 E2E** test metodu ve AI kapsam ajanının yazıp projeye eklediği birim testleri (`ai/generated`). Parametreli testlerin her satırı ayrı çalıştığı için Maven yaklaşık 200 birim, 215 entegrasyon ve 23 E2E çalıştırma gösterir. Her gereksinimin en az bir testi vardır, uygulamadaki 37 sayfanın hepsi en az bir E2E testinde açılır.

### E2E sayfa kapsamı

E2E testleri çalışırken her istek sunucu tarafında kaydedilir (`PageVisitRecorder`). En son çalışan `PageCoverageE2E`, uygulamadaki bütün sayfa adreslerini Spring'den alır ve E2E testlerinde hiç açılmamış sayfa kalırsa başarısız olur. Yeni bir sayfa eklenip E2E testi yazılmazsa pipeline durur. Sonuç `target/e2e-sayfa-kapsami.md` dosyasına yazılır.

| Rol | Akış | Test |
|---|---|---|
| Ziyaretçi | Arama, etkinlik ve sanatçı sayfası, kayıt, giriş, iletişim formu, destek sayfası | `EventJourneyE2E`, `AuthJourneyE2E`, `SupportJourneyE2E` |
| Müşteri | Koltuk seçme, ödeme, Biletlerim ve iptal, takip, favori, bildirim, bekleme listesi, profil fotoğrafı ve telefon, şifre değiştirme | `TicketJourneyE2E`, `FollowJourneyE2E`, `AccountJourneyE2E` |
| Organizatör | Etkinlik oluşturma ve düzenleme, sanatçı ve mekan ekleme, satışlar | `EventJourneyE2E`, `OrganizerJourneyE2E` |
| Admin | Kullanıcı kilitleme, mesajlar, kategoriler, tüm etkinlikler, satışlar | `AdminJourneyE2E`, `AdminManagementJourneyE2E`, `SupportJourneyE2E` |

### Kod kapsamı (JaCoCo)

Birim, entegrasyon ve E2E testleri çalışırken JaCoCo hangi satırların ve dalların (if/else) çalıştığını ölçer. Üç test seviyesi aynı ölçüm dosyasına (`target/jacoco.exec`) yazar, rapor hepsini birlikte gösterir. Uygulamayı açarken örnek veri yükleyen sınıflar (`DataInitializer`, `Demo*Initializer`) ve `main` sınıfı testlerde çalışmadığı için ölçüme katılmaz.

- Rapor: `./mvnw verify` sonrasında `target/site/jacoco/index.html`
- Kalite kapısı: satır kapsamı en az **%85**, dal kapsamı en az **%75**. Altına düşerse Jenkins'teki Coverage aşaması başarısız olur ve deploy yapılmaz. Kapıyı elle denemek için: `./mvnw jacoco:check@kapsam-esigi`

Hangi rolün hangi sayfaya girebileceği `src/test/resources/yetki-matrisi.csv` dosyasında tablo olarak durur, parametrik bir test bu tabloyu satır satır kontrol eder.

### Gereksinim izlenebilirliği

Her test, doğruladığı gereksinimin kodunu JUnit `@Tag` etiketiyle taşır. Örneğin kayıt testi `@Tag("F-01")` ve `@Tag("G-01")` etiketlerine sahiptir. Böylece gereksinimlerle testler arasında bir izlenebilirlik matrisi oluşur:

- Bir gereksinimin bütün testleri tek komutla çalıştırılabilir: `./mvnw verify '-Dgroups=F-11'`
- AI ajanı bu matrisi koddan okur. Hiç testi olmayan gereksinimi LLM'e sormadan, her çalıştırmada kesin olarak **Eksik** sayar ve Jenkins'te o gereksinimin kapsam testi atlanmış (skipped) olarak görünür.

## 🧬 AI Kapsam Ajanı

Jenkins'te Coverage aşamasından hemen sonra çalışır (`AiCoverageAgent`). JaCoCo raporunda hiçbir testin çalıştırmadığı **kırmızı satırları** bulur, en çok kırmızı satırı olan 3 sınıf için LLM'e JUnit 5 + Mockito birim testi yazdırır.

- **Az token:** LLM'e sınıfın tamamı ya da bütün proje gönderilmez. Yalnızca sınıf başlığı, kırmızı satırı olan metotlar (satır numarası ve `✗` / `◐` işaretiyle), bu metotların çağırdığı yardımcı metotlar ve bu kodda geçen tiplerin imzaları gönderilir. Örneğin 184 satırlık `TicketService` için yaklaşık 90 satır gider.
- **Doğrulama:** LLM'in yazdığı test ajan tarafından derlenir ve iki kez üst üste çalıştırılır. Derlenmez ya da başarısız olursa hata çıktısı LLM'e geri verilir, en fazla iki kez düzelttirilir.
- **Projeye ekleme:** Geçen test `src/test/java/com/eventify/ai/generated/<Sınıf>AiTest.java` olarak, her test metodunun prompt'u `.github/prompts/<Sınıf>AiTest/` klasörüne yazılır. Sonraki pipeline'ların Unit Test aşamasında diğer testlerle birlikte otomatik çalışır ve kapsamı artırır.
- **Rapor:** `kapsam-raporu.md` kırmızı satırı olan sınıfları, seçilen hedefleri, gönderilen kod satırı ve prompt boyutunu, sonucu gösterir; `kapsam-llm-kayitlari.md` bütün prompt ve cevapları içerir.

## 🤖 AI Test Ajanı

Jenkins'te kapsam ajanından sonra, deploy'dan önce çalışır (`src/test/java/com/eventify/ai`). LLM olarak Google AI Studio'nun ücretsiz planıyla **Gemini API** (`gemini-3.8-flash`) kullanılır, Google'ın OpenAI uyumlu adresi üzerinden çağrılır. `LLM_BASE_URL`, `LLM_MODEL` ve `LLM_TOKENS_PER_MINUTE` ayarlarıyla OpenAI uyumlu başka bir API (örneğin Groq) seçilebilir.

Ajan kendi test verisini (kullanıcılar, etkinlikler, satılmış biletler, takipler) oluşturur ve uygulamayı ayağa kaldırır, sonra şu adımlarla çalışır:

1. **Gereksinim analizi:** Testlerdeki `@Tag` etiketlerinden izlenebilirlik matrisini çıkarır. Testi olmayan gereksinimler kesin olarak eksik sayılır. Testi olan her gereksinim için [`docs/02-functional-requirements.md`](docs/02-functional-requirements.md)'deki kabul kriterleri ile o gereksinimin test adlarını LLM'e verir, kriterlerin hepsinin mi yoksa bir kısmının mı test edildiğini (testli veya zayıf) sorar.
2. **Senaryo üretimi ve çalıştırma:** Eksik görülen konulara öncelik veren 12 senaryo ürettirir (rol yetkileri, sınır değerler, CSRF, başkasının kaydına erişim). Her senaryoyu çalışan uygulamaya gerçek HTTP isteği olarak gönderir ve beklenen sonuçla karşılaştırır. Senaryolar birbirini etkilemesin diye her senaryodan önce test verisi ilk haline döndürülür (H2 veritabanının anlık görüntüsü geri yüklenir).
3. **Değerlendirme:** Farklı çıkan sonuçları LLM'e geri verir, sonucun uygulama hatası mı yoksa senaryodaki beklentinin hatası mı olduğunu sorar. LLM karar vermeden önce kanıtları yazar: isteği hangi rol gönderdi, kayıt kime ait, adres tablosu ne bekliyor. İsteğin adres tablosundaki satırını LLM'e ajan kendisi bulup verir, böylece LLM yanlış satıra bakarak karar veremez.
4. **İkinci kontrol:** LLM bir sonuca uygulama hatası derse karar yeniden sorulur. LLM, gerçek sonucu doğru kılan bir cümleyi gereksinim belgesinden birebir kopyalarsa ve ajan bu cümlenin belgede gerçekten geçtiğini doğrularsa karar beklenti hatasına çevrilir. Uydurulan cümle ve gerçek sonucun durum kodunu (örneğin `302`) içermeyen cümle kabul edilmez.

Kritik bir senaryoda uygulama hatası bulunursa aşama başarısız olur ve **deploy yapılmaz**. Senaryolar Jenkins'in test sonuçlarında tek tek görünür.

Her istekte cevap payı, sağlayıcının dakikalık token sınırına (`LLM_TOKENS_PER_MINUTE`) ve prompt'un uzunluğuna göre hesaplanır; prompt ile cevabın toplamı bu sınırın altında kalır. Dakikalık sınırı düşük olan Groq gibi bir sağlayıcıda bu değer `8000` yapılır. Gemini'nin ücretsiz planında dakikalık ve günlük istek sınırları proje başınadır ve Google AI Studio'daki Rate limit sayfasında görünür. Sınıra takılan istek sağlayıcının bildirdiği süre kadar bekleyip, JSON'u bozuk gelen cevap da kısa bir beklemeden sonra tekrar gönderilir. LLM kayıtları ajan hata verse bile `llm-kayitlari.md` dosyasına yazılır. Cevap payı küçükse ajan daha az senaryo ister (en az 4, en fazla 12), böylece cevap yarıda kesilmez.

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

AI ajanını yerelde çalıştırmak için `.env` dosyasına Google AI Studio'dan alınan Gemini anahtarı `LLM_API_KEY` olarak eklenir. Anahtar yoksa ajan atlanır, anahtar repoya yazılmaz. Başka bir sağlayıcı kullanılacaksa `.env`'e şunlar da yazılır:

| Ayar | Gemini (varsayılan) | Groq |
|---|---|---|
| `LLM_BASE_URL` | `https://generativelanguage.googleapis.com/v1beta/openai` | `https://api.groq.com/openai/v1` |
| `LLM_MODEL` | `gemini-3.8-flash` | `openai/gpt-oss-120b` |
| `LLM_TOKENS_PER_MINUTE` | `250000` | `8000` |

| Komut | Ne yapar |
|---|---|
| `./mvnw verify jacoco:report@rapor` | Testler ve JaCoCo raporu (kapsam ajanından önce) |
| `./mvnw verify -DskipUnitTests=true '-Dit.test=AiCoverageAgent'` | AI kapsam ajanı, rapor `target/ai-agent/kapsam-raporu.md` dosyasına yazılır |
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
| AI Coverage Agent | AI kapsam ajanını çalıştırır, eklenen testleri, kapsam raporunu ve LLM kayıtlarını build'e ekler |
| AI Agent Test | AI test ajanını çalıştırır, raporu ve LLM kayıtlarını build'e ekler. LLM anahtarı Jenkins'te `llm-api-key` adlı Secret text olarak saklanır |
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
- [x] AI Test Ajanı ve hata analizi
- [x] AI Kapsam Ajanı: JaCoCo'nun kırmızı satırları için test yazıp projeye ekler
- [x] JaCoCo kod kapsamı ve kalite kapısı
- [x] PDD: katmanlı dokümantasyon, geliştirme ve test prompt'ları
- [ ] Ayrı fonksiyonel ve güvenlik ajanları (bonus)

---

<div align="center">

Geliştirici: **Sinem Yaman** · YDG Dönem Sonu Projesi

</div>
