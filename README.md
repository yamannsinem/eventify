<div align="center">

# 🎟️ eventify

### Etkinlik, Bilet Satış ve Sanatçı/Kategori Takip Platformu

*Uçtan uca test otomasyonu, Jenkins CI/CD ve LLM tabanlı AI Test Ajanları ile doğrulanan bir Spring Boot uygulaması*

<br/>

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Mockito](https://img.shields.io/badge/Mockito-78A641?style=for-the-badge)
![Selenium](https://img.shields.io/badge/Selenium-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![Jenkins](https://img.shields.io/badge/Jenkins-D24939?style=for-the-badge&logo=jenkins&logoColor=white)
![LLM API](https://img.shields.io/badge/LLM-Groq_API-F55036?style=for-the-badge)
![Ollama](https://img.shields.io/badge/Ollama-opsiyonel-000000?style=for-the-badge&logo=ollama&logoColor=white)

![Durum](https://img.shields.io/badge/durum-geli%C5%9Ftiriliyor-yellow?style=flat-square)
![Ders](https://img.shields.io/badge/ders-YDG-blue?style=flat-square)

<br/>

[Hakkında](#hakkinda) •
[Modüller](#moduller) •
[Mimari](#mimari) •
[CI/CD](#cicd) •
[Testler](#testler) •
[AI Ajanları](#ai-ajanlari) •
[Kurulum](#kurulum) •
[Yol Haritası](#yol-haritasi)

</div>

---

> [!NOTE]
> Bu proje **YDG – Yazılım Doğrulama ve Geçerleme** dersi dönem sonu projesi olarak geliştirilmektedir.
> Projenin asıl odağı büyük bir uygulama yazmak değil; gerçek bir uygulama üzerinde **farklı test yöntemlerini uygulamak** ve bunları **uçtan uca otomatikleştiren** bir doğrulama altyapısı kurmaktır.

> [!IMPORTANT]
> 🚧 Proje aktif geliştirme aşamasındadır. Güncel ilerleme için [Yol Haritası](#yol-haritasi) bölümüne bakabilirsiniz.

---

## 📑 İçindekiler

1. [Proje Hakkında](#hakkinda)
2. [Kullanıcı Rolleri ve Yetki Matrisi](#roller)
3. [Modüller ve Özellikler](#moduller)
4. [İş Kuralları ve İzlenebilirlik](#is-kurallari)
5. [Sistem Mimarisi](#mimari)
6. [Veri Modeli](#veri-modeli)
7. [CI/CD Pipeline](#cicd)
8. [Test Stratejisi](#testler)
9. [AI Test Ajanları](#ai-ajanlari)
10. [Güvenlik Kontrolleri](#guvenlik)
11. [Teknoloji Yığını](#teknoloji)
12. [Proje Yapısı](#yapi)
13. [Kurulum ve Çalıştırma](#kurulum)
14. [Yol Haritası](#yol-haritasi)
15. [Commit Kuralları](#commit)

---

<a name="hakkinda"></a>
## 📖 Proje Hakkında

### 🎯 Çözülen Problem

| Taraf | Yaşanan Sorun | eventify'ın Çözümü |
|---|---|---|
| 🎫 **Etkinlik takipçisi** | Sevdiği sanatçının konser duyuruları dağınık kanallarda kalıyor, etkinlikler kaçırılıyor. | Sanatçı ve kategori **takip sistemi**; takip edilen sanatçının yeni etkinliğinde **otomatik bildirim**. |
| 💺 **Bilet alıcı** | Ödeme sırasında koltuğun başkasına satılması, aynı koltuğun iki kişiye satılması. | **10 dakikalık geçici koltuk ayırma** ve çakışma kontrolü ile güvenli satın alma akışı. |
| 🎤 **Organizatör** | Küçük ölçekli etkinlikler için sade bir etkinlik ve satış yönetim aracı bulunamaması. | Kendi etkinliklerini oluşturup yönetebileceği ve satışlarını izleyebileceği **organizatör paneli**. |

### 🧪 Projenin Doğrulama Hedefi

Her kod değişikliği `git push` ile birlikte Jenkins tarafından algılanır ve otomatik olarak şu kalite kapılarından geçirilir:

```
Build  →  Unit Test  →  Integration Test  →  Selenium E2E  →  AI Agent Test  →  Local Deploy
```

Herhangi bir aşama başarısız olursa pipeline durur ve **deploy gerçekleştirilmez**. Böylece hatalar canlıya çıkmadan yakalanır.

---

<a name="roller"></a>
## 👥 Kullanıcı Rolleri ve Yetki Matrisi

| Rol | Açıklama |
|---|---|
| 👑 **ADMIN** | Sistemin tamamını yönetir: kullanıcılar, roller, kategoriler ve tüm etkinlikler. |
| 🎤 **ORGANIZER** | Kendi etkinliklerini oluşturur, düzenler ve satışlarını takip eder. |
| 🎫 **USER** | Etkinlik arar, bilet satın alır, sanatçı ve kategorileri takip eder. |
| 👀 **Ziyaretçi** | Giriş yapmadan yalnızca etkinlikleri görüntüleyebilir. |

<details open>
<summary><b>🔐 Yetki Matrisi (tıklayarak gizle/göster)</b></summary>
<br/>

| İşlem | 👑 ADMIN | 🎤 ORGANIZER | 🎫 USER | 👀 Ziyaretçi |
|---|:---:|:---:|:---:|:---:|
| Etkinlikleri listeleme ve arama | ✅ | ✅ | ✅ | ✅ |
| Etkinlik oluşturma | ✅ | ✅ | ❌ | ❌ |
| Etkinlik düzenleme / silme | ✅ *(tümü)* | ✅ *(yalnızca kendi)* | ❌ | ❌ |
| Kategori yönetimi | ✅ | ❌ | ❌ | ❌ |
| Sanatçı yönetimi | ✅ | ✅ | ❌ | ❌ |
| Mekan ve koltuk planı yönetimi | ✅ | ✅ | ❌ | ❌ |
| Koltuk seçme ve bilet satın alma | ❌ | ❌ | ✅ | ❌ *(girişe yönlendirilir)* |
| Bilet iptali | ✅ | ❌ | ✅ *(yalnızca kendi)* | ❌ |
| Sanatçı / kategori takibi | ❌ | ❌ | ✅ | ❌ |
| Satış raporu | ✅ *(tümü)* | ✅ *(kendi etkinlikleri)* | ❌ | ❌ |
| Kullanıcı yönetimi ve rol atama | ✅ | ❌ | ❌ | ❌ |
| Admin paneli (`/admin/**`) | ✅ | ❌ | ❌ | ❌ |

</details>

> Yetkisiz her istek `403 Forbidden`, oturumsuz her korumalı istek ise giriş sayfasına yönlendirme ile sonuçlanır. Bu davranışlar hem klasik testlerle hem de **Güvenlik Test Ajanı** ile doğrulanır.

---

<a name="moduller"></a>
## 🧩 Modüller ve Özellikler

Uygulama **4 modül** ve **20 özellikten** oluşur. Her özellik bir kimlik numarası (`F-xx`) taşır; GitHub Issues, commit mesajları ve testler bu numaralarla ilişkilendirilir.

### 🔑 M1 – Kullanıcı ve Kimlik Yönetimi

| ID | Özellik | Açıklama | Rol |
|---|---|---|---|
| F-01 | Kayıt Ol | E-posta benzersizliği kontrolü, şifrenin BCrypt ile saklanması | Ziyaretçi |
| F-02 | Giriş / Çıkış | Spring Security form tabanlı kimlik doğrulama ve oturum yönetimi | Tümü |
| F-03 | Profil Yönetimi | Ad, e-posta ve iletişim bilgilerinin görüntülenmesi ve güncellenmesi | Tümü |
| F-04 | Şifre Değiştirme | Eski şifre doğrulaması ve şifre kuralı kontrolü | Tümü |
| F-05 | Kullanıcı Yönetimi | Kullanıcı listeleme, rol atama, hesap kilitleme/açma | ADMIN |

### 🎪 M2 – Etkinlik ve Katalog Yönetimi

| ID | Özellik | Açıklama | Rol |
|---|---|---|---|
| F-06 | Etkinlik Yönetimi | Etkinlik oluşturma, düzenleme, iptal etme ve silme | ORGANIZER, ADMIN |
| F-07 | Kategori Yönetimi | Konser, tiyatro, stand-up, festival vb. kategorilerin yönetimi | ADMIN |
| F-08 | Sanatçı Yönetimi | Sanatçı profili oluşturma ve etkinliklerle ilişkilendirme | ORGANIZER, ADMIN |
| F-09 | Mekan ve Koltuk Planı | Mekan tanımlama, salon/blok/sıra bazlı koltuk planı oluşturma | ORGANIZER, ADMIN |
| F-10 | Arama ve Filtreleme | Tarih, şehir, kategori ve sanatçıya göre etkinlik arama | Tümü |

### 💺 M3 – Bilet ve Rezervasyon

| ID | Özellik | Açıklama | Rol |
|---|---|---|---|
| F-11 | Koltuk Seçimi | Etkinliğe ait koltuk haritası üzerinden boş koltuk seçimi | USER |
| F-12 | Geçici Ayırma | Seçilen koltuğun 10 dakika boyunca kullanıcıya ayrılması, süre dolunca otomatik serbest bırakılması | USER |
| F-13 | Satın Alma | Simüle ödeme ile bilet oluşturma ve koltuğun satıldı olarak işaretlenmesi | USER |
| F-14 | İptal ve İade | Kurallar dahilinde bilet iptali ve iade kaydı oluşturulması | USER, ADMIN |
| F-15 | Biletlerim | Kullanıcının aktif/geçmiş biletleri ve benzersiz bilet kodu | USER |

### 🔔 M4 – Takip ve Bildirim

| ID | Özellik | Açıklama | Rol |
|---|---|---|---|
| F-16 | Sanatçı Takibi | Sanatçıyı takip etme / takibi bırakma | USER |
| F-17 | Kategori Takibi | İlgilenilen kategorileri takip etme | USER |
| F-18 | Yeni Etkinlik Bildirimi | Takip edilen sanatçı veya kategoride yeni etkinlik açıldığında uygulama içi bildirim | USER |
| F-19 | Favori Etkinlikler | Etkinlikleri favorilere ekleme ve listeleme | USER |
| F-20 | Kişisel Akış | Takip edilen sanatçı ve kategorilere göre "Senin İçin" etkinlik akışı | USER |

---

<a name="is-kurallari"></a>
## 📏 İş Kuralları ve İzlenebilirlik

Testlerin neyi doğruladığı açıkça görülebilsin diye her iş kuralı bir kimlik (`BR-xx`) taşır ve hangi test seviyelerinde doğrulandığı aşağıdaki matriste izlenir.

| ID | İş Kuralı | Unit | Integration | E2E | AI Ajanı |
|---|---|:---:|:---:|:---:|:---:|
| BR-01 | Kapasitesi dolan etkinliğe bilet satılamaz. | ✅ | ✅ | | ⚙️ |
| BR-02 | Aynı etkinlikte aynı koltuk birden fazla kişiye ayrılamaz veya satılamaz. | ✅ | ✅ | | ⚙️ |
| BR-03 | Geçici koltuk ayırma 10 dakika sonra otomatik olarak düşer. | ✅ | ✅ | | ⚙️ |
| BR-04 | Başlangıç tarihi geçmiş etkinliğe bilet satılamaz. | ✅ | | | ⚙️ |
| BR-05 | Bir kullanıcı bir etkinlik için en fazla 6 bilet alabilir. | ✅ | ✅ | | ⚙️ |
| BR-06 | Etkinliğe 24 saatten az kala bilet iptal edilemez. | ✅ | | | ⚙️ |
| BR-07 | Organizatör yalnızca kendi etkinliğini düzenleyebilir veya silebilir. | ✅ | ✅ | ✅ | 🛡️ |
| BR-08 | Bilet satışı yapılmış etkinlik silinemez, yalnızca iptal edilebilir. | ✅ | ✅ | | ⚙️ |
| BR-09 | Kilitlenmiş hesap sisteme giriş yapamaz. | ✅ | ✅ | ✅ | 🛡️ |
| BR-10 | Her e-posta adresi yalnızca bir hesapta kullanılabilir. | ✅ | ✅ | | ⚙️ |

<sub>⚙️ Fonksiyonel Test Ajanı · 🛡️ Güvenlik Test Ajanı</sub>

---

<a name="mimari"></a>
## 🏗️ Sistem Mimarisi

Uygulama katmanlı mimari ile **özellik bazlı paketleme** (package-by-feature) yaklaşımıyla geliştirilmektedir.

```mermaid
flowchart TB
    U["👤 Kullanıcı (Tarayıcı)"] -->|HTTP| SEC["🔐 Spring Security<br/>Authentication + Authorization"]
    SEC --> C["🎛️ Controller Katmanı<br/>Thymeleaf MVC + REST"]
    C --> S["⚙️ Service Katmanı<br/>İş kuralları BR-01 ... BR-10"]
    S --> R["🗂️ Repository Katmanı<br/>Spring Data JPA"]
    R --> DB[("🐘 PostgreSQL")]

    subgraph AI["🤖 AI Test Agent"]
        A1["🧠 Genel Test Ajanı"]
        A2["⚙️ Fonksiyonel Ajan"]
        A3["🛡️ Güvenlik Ajanı"]
    end

    AI -->|"Prompt / Yanıt"| OL["☁️ LLM API - Groq<br/>OpenAI uyumlu"]
    AI -.->|"alternatif"| OLL["🦙 Ollama - Yerel LLM<br/>opsiyonel"]
    AI -->|"Üretilen senaryoları çalıştırır"| SEC
```

---

<a name="veri-modeli"></a>
## 🗃️ Veri Modeli

```mermaid
erDiagram
    ROLE ||--o{ USER : "atanır"
    USER ||--o{ EVENT : "düzenler"
    CATEGORY ||--o{ EVENT : "içerir"
    VENUE ||--o{ EVENT : "ev sahipliği yapar"
    VENUE ||--|{ SEAT : "sahiptir"
    EVENT }o--o{ ARTIST : "sahne alır"
    EVENT ||--o{ SEAT_HOLD : "için"
    SEAT ||--o{ SEAT_HOLD : "ayrılır"
    USER ||--o{ SEAT_HOLD : "oluşturur"
    EVENT ||--o{ TICKET : "için"
    SEAT ||--o{ TICKET : "atanır"
    USER ||--o{ TICKET : "satın alır"
    USER ||--o{ FOLLOW : "takip eder"
    ARTIST ||--o{ FOLLOW : "takip edilir"
    CATEGORY ||--o{ FOLLOW : "takip edilir"
    USER ||--o{ NOTIFICATION : "alır"

    USER {
        Long id PK
        String email UK
        String passwordHash
        String fullName
        boolean locked
    }
    EVENT {
        Long id PK
        String title
        LocalDateTime startsAt
        String city
        int capacity
        String status
    }
    SEAT_HOLD {
        Long id PK
        LocalDateTime expiresAt
    }
    TICKET {
        Long id PK
        String code UK
        BigDecimal price
        String status
    }
```

---

<a name="cicd"></a>
## 🔄 CI/CD Pipeline

Her `git push` işleminden sonra Jenkins depodaki değişikliği algılar ve pipeline'ı otomatik başlatır. Aşamalar sıralıdır; **bir aşama başarısız olursa sonraki aşamalara geçilmez ve deploy yapılmaz.**

```mermaid
flowchart LR
    A["📝 Code Commit"] --> B["🔨 Build"]
    B --> C["🧪 Unit Test"]
    C --> D["🔗 Integration Test"]
    D --> E["🌐 E2E Test<br/>Selenium"]
    E --> F["🤖 AI Agent Test"]
    F --> G["🚀 Local Deploy"]

    B -. hata .-> X["⛔ Pipeline durdu<br/>Deploy YOK"]
    C -. hata .-> X
    D -. hata .-> X
    E -. hata .-> X
    F -. hata .-> X

    style G fill:#2ea44f,color:#fff
    style X fill:#d73a49,color:#fff
```

| # | Aşama | Ne Yapılır | Komut / Araç | Başarısızlıkta |
|:---:|---|---|---|---|
| 1 | **Code Commit** | Jenkins, GitHub deposundaki yeni commit'i algılar | Poll SCM / Webhook | — |
| 2 | **Build** | Bağımlılıklar çözülür, proje derlenir | `mvn -B clean compile` | ⛔ Durur |
| 3 | **Unit Test** | Service sınıfları ve iş kuralları izole test edilir | `mvn test` (Surefire) | ⛔ Durur |
| 4 | **Integration Test** | Katmanlar ve veritabanı birlikte test edilir | `mvn verify` (Failsafe) | ⛔ Durur |
| 5 | **E2E Test** | Uygulama test portunda başlatılır, Selenium senaryoları çalışır | `mvn verify -Pe2e` | ⛔ Durur |
| 6 | **AI Agent Test** | LLM ile yeni senaryolar üretilir, çalıştırılır, raporlanır | `ai-agent` modülü + LLM API | ⛔ Durur |
| 7 | **Local Deploy** | Paket oluşturulur, uygulama yerelde ayağa kaldırılır, sağlık kontrolü yapılır | `java -jar` + `/actuator/health` | — |

📊 Test sonuçları Jenkins üzerinde **JUnit raporu** olarak, AI ajanı çıktıları ise **build artifact** olarak her build'de görüntülenebilir.

---

<a name="testler"></a>
## 🧪 Test Stratejisi

```
                    ▲
                   ╱ ╲          🤖 AI Agent Test
                  ╱───╲         Klasik testlerin kapsamadığı durumlar
                 ╱     ╲
                ╱  E2E  ╲       🌐 Selenium — gerçek kullanıcı senaryoları
               ╱─────────╲
              ╱Integration╲     🔗 Katmanlar arası etkileşim + veritabanı
             ╱─────────────╲
            ╱   Unit Test   ╲   🧪 Sınıf ve metot seviyesi, izole testler
           ╱─────────────────╲
```

| Seviye | Araçlar | Kapsam | Dosya Deseni |
|---|---|---|---|
| 🧪 **Unit** | JUnit 5, Mockito, `@ParameterizedTest` | Service sınıfları ve iş kuralları; repository'ler mock'lanır | `*Test.java` |
| 🔗 **Integration** | Spring Boot Test, MockMvc, `@DataJpaTest`, H2 | Controller → Service → Repository → DB akışı, güvenlik filtreleri | `*IT.java` |
| 🌐 **E2E** | Selenium WebDriver (headless Chrome) | Tarayıcı üzerinden uçtan uca kullanıcı senaryoları | `*E2E.java` |
| 🤖 **AI** | LLM API (Groq) + Java HTTP Client | Kapsam analizi, yeni senaryo üretimi ve çalıştırılması | `ai-agent/` |

<details>
<summary><b>🌐 Planlanan E2E Senaryoları</b></summary>
<br/>

| ID | Senaryo | Beklenen Sonuç |
|---|---|---|
| E2E-01 | Kullanıcı kayıt olur → giriş yapar → etkinlik arar → koltuk seçer → bilet satın alır | Bilet "Biletlerim" sayfasında görünür |
| E2E-02 | USER rolündeki kullanıcı `/admin` adresine gider | Erişim engellenir (403 sayfası) |
| E2E-03 | Organizatör yeni etkinlik oluşturur | Etkinlik listede ve arama sonuçlarında görünür |
| E2E-04 | Kullanıcı sanatçıyı takip eder, organizatör o sanatçı için etkinlik açar | Kullanıcıya bildirim düşer |
| E2E-05 | Kilitli hesapla giriş denenir | Giriş reddedilir, uyarı mesajı gösterilir |
| E2E-06 | Kullanıcı yanlış şifreyle giriş yapar | Hata mesajı gösterilir, oturum açılmaz |

</details>

---

<a name="ai-ajanlari"></a>
## 🤖 AI Test Ajanları

AI ajanları yalnızca mevcut test sonuçlarını yorumlamakla kalmaz; **klasik testlerin kapsamadığı durumları analiz ederek yeni test senaryoları üretir, bu senaryoları çalışan uygulama üzerinde kontrollü biçimde çalıştırır ve sonuçları raporlar.**

### 🔌 LLM Bağlantısı

Ajanlar, **OpenAI uyumlu** `/chat/completions` arayüzünü kullanan tek bir `LlmClient` üzerinden modelle konuşur. Varsayılan sağlayıcı ücretsiz katmanıyla **Groq API**'dir. Aynı istemci, kod değiştirmeden yalnızca yapılandırmayla **yerel Ollama**'ya da yönlendirilebilir.

```yaml
# application.yml
eventify:
  ai:
    base-url: ${LLM_BASE_URL:https://api.groq.com/openai/v1}   # Ollama için: http://localhost:11434/v1
    model: ${LLM_MODEL}
    api-key: ${LLM_API_KEY}          # Asla koda veya repoya yazılmaz
    max-scenarios-per-run: 10        # Ücretsiz katman limitlerini korumak için
```

| Sağlayıcı | Kullanım | Not |
|---|---|---|
| ☁️ **Groq API** | Varsayılan | Ücretsiz katman, kredi kartı gerektirmez, hızlı yanıt |
| 🦙 **Ollama** | Opsiyonel / yedek | İnternet veya API limiti sorununda yerel çalıştırma |

> [!CAUTION]
> API anahtarı yalnızca ortam değişkeni (`LLM_API_KEY`) ve Jenkins **Credentials** ile verilir. Depo herkese açık olduğundan anahtar hiçbir dosyaya, commit'e veya loga yazılmaz.

### 👥 Ajanlar

| Ajan | Durum | Görevi |
|---|---|---|
| 🧠 **Genel AI Test Ajanı** | Temel | Gereksinimleri ve mevcut test kapsamını analiz eder, eksik senaryoları üretir, çalıştırır, logları inceleyerek olası hata nedenlerini raporlar |
| ⚙️ **Fonksiyonel Test Ajanı** | Ek | İş kurallarını (BR-01 … BR-10) zorlayan uç durum ve sınır değer senaryoları üretir |
| 🛡️ **Güvenlik Test Ajanı** | Ek | Rol yetkilerini karşılaştırır; yetkisiz erişim, IDOR ve oturumsuz API isteklerini dener |

### ⚡ Çalışma Akışı

```mermaid
sequenceDiagram
    autonumber
    participant J as Jenkins
    participant AG as AI Test Agent
    participant OL as LLM API (Groq)
    participant APP as eventify Test Ortamı
    participant R as AI Raporları

    J->>AG: AI Agent aşamasını başlat
    AG->>AG: Gereksinimler, endpoint listesi ve mevcut testleri topla
    AG->>OL: Prompt - kapsam analizi ve senaryo üretimi
    OL-->>AG: JSON formatında test senaryoları
    loop Her senaryo için
        AG->>APP: HTTP isteği (ilgili rolün oturumuyla)
        APP-->>AG: Yanıt (durum kodu, içerik)
        AG->>AG: Beklenen ve gerçekleşen sonucu karşılaştır
    end
    AG->>OL: Başarısız sonuçlar ve loglar - kök neden analizi
    OL-->>AG: Olası hata nedenleri
    AG->>R: Prompt, ham yanıt ve HTML rapor kaydı
    AG-->>J: Başarılı / Başarısız
```

### 📄 Örnek Üretilen Senaryo

```json
{
  "id": "SEC-007",
  "agent": "security",
  "title": "USER rolü başka bir organizatörün etkinliğini düzenleyemez",
  "role": "USER",
  "method": "POST",
  "url": "/organizer/events/12/edit",
  "expectedStatus": 403,
  "relatedRule": "BR-07",
  "rationale": "Yetkisiz düzenleme girişimi mevcut testlerde yalnızca ORGANIZER rolü için kontrol ediliyor."
}
```

### 📂 Ajan Çıktıları

Her Jenkins build'inde aşağıdaki dosyalar üretilir ve artifact olarak arşivlenir. Böylece **LLM'e gönderilen istekler, kullanılan promptlar ve modelden dönen yanıtlar** her zaman gösterilebilir.

```
reports/ai/<build-no>/
├── prompts/          # LLM'e gönderilen promptlar
├── responses/        # Modelden dönen ham yanıtlar
├── scenarios.json    # Üretilen ve çalıştırılan senaryolar
├── summary.json      # Başarılı / başarısız özet
└── ai-report.html    # İnsan tarafından okunabilir rapor
```

> **Kalite kapısı:** Güvenlik ajanı beklenen `403` yerine `200` alırsa veya kritik bir iş kuralı ihlali tespit edilirse AI aşaması **başarısız** sayılır ve deploy engellenir.

---

<a name="guvenlik"></a>
## 🛡️ Güvenlik Kontrolleri

- 🔐 Şifreler **BCrypt** ile hash'lenerek saklanır, düz metin şifre tutulmaz.
- 🧭 URL bazlı (`/admin/**`, `/organizer/**`) ve metot bazlı (`@PreAuthorize`) **rol kontrolü**.
- 🧾 **Sahiplik kontrolü:** Organizatör başka bir organizatörün kaynağına erişemez (IDOR koruması).
- 🛑 Oturumsuz isteklerin giriş sayfasına yönlendirilmesi, yetkisiz isteklerin `403` ile reddedilmesi.
- 🧱 Formlarda **CSRF** koruması (Spring Security varsayılanı).
- 🔒 Hesap kilitleme ile kilitli kullanıcının girişinin engellenmesi.
- 🗝️ LLM API anahtarı ve veritabanı şifresi gibi gizli bilgiler koda yazılmaz; ortam değişkeni ve Jenkins Credentials ile yönetilir.
- 🧪 Tüm bu kontroller hem klasik testlerle hem de Güvenlik Test Ajanı ile **her build'de** yeniden doğrulanır.

---

<a name="teknoloji"></a>
## 🛠️ Teknoloji Yığını

| Alan | Teknoloji |
|---|---|
| **Dil** | Java 21 |
| **Backend** | Spring Boot 3, Spring MVC, Spring Data JPA |
| **Frontend** | Thymeleaf, HTML5, CSS3, JavaScript |
| **Kimlik Doğrulama / Yetkilendirme** | Spring Security (form login, BCrypt, rol bazlı erişim) |
| **Veritabanı** | PostgreSQL (uygulama), H2 (testler) |
| **Build** | Maven |
| **Unit / Integration Test** | JUnit 5, Mockito, Spring Boot Test, MockMvc |
| **E2E Test** | Selenium WebDriver (headless Chrome) |
| **Kod Kapsamı** | JaCoCo |
| **CI/CD** | Jenkins (Declarative Pipeline), Git, GitHub |
| **AI Test Ajanı** | Groq API (OpenAI uyumlu, ücretsiz katman), Java HTTP Client · opsiyonel: Ollama |
| **Deploy** | Yerel makine (`java -jar`) |

---

<a name="yapi"></a>
## 📁 Proje Yapısı

```
eventify/
├── src/
│   ├── main/
│   │   ├── java/com/eventify/
│   │   │   ├── config/          # Security ve uygulama yapılandırması
│   │   │   ├── user/            # M1 – Kullanıcı ve Kimlik
│   │   │   ├── event/           # M2 – Etkinlik ve Katalog
│   │   │   ├── ticket/          # M3 – Bilet ve Rezervasyon
│   │   │   ├── follow/          # M4 – Takip ve Bildirim
│   │   │   └── common/          # Ortak hata yönetimi, DTO'lar
│   │   └── resources/
│   │       ├── templates/       # Thymeleaf sayfaları
│   │       ├── static/          # CSS, JS, görseller
│   │       └── application.yml
│   └── test/java/com/eventify/
│       ├── unit/                # *Test.java
│       ├── integration/         # *IT.java
│       └── e2e/                 # *E2E.java (Selenium)
├── ai-agent/                    # AI Test Ajanları
│   └── prompts/                 # Prompt şablonları
├── docs/                        # Gereksinimler, test planı, ekran görüntüleri
├── reports/ai/                  # AI ajanı çıktıları
├── Jenkinsfile
├── pom.xml
└── README.md
```

---

<a name="kurulum"></a>
## ⚙️ Kurulum ve Çalıştırma

### Gereksinimler

| Araç | Sürüm | Kullanım Amacı |
|---|---|---|
| JDK | 21 | Uygulamanın derlenmesi ve çalıştırılması |
| Maven | 3.9+ | Build ve test |
| PostgreSQL | 15+ (veya Docker) | Uygulama veritabanı |
| Google Chrome | Güncel | Selenium E2E testleri |
| Groq API anahtarı | Ücretsiz katman | AI Test Ajanları |
| Ollama *(opsiyonel)* | Güncel | Yerel LLM ile çalıştırma |
| Jenkins | LTS | CI/CD pipeline |

### 1️⃣ Depoyu klonlayın

```bash
git clone https://github.com/yamannsinem/eventify.git
cd eventify
```

### 2️⃣ Veritabanını başlatın

```bash
docker run -d --name eventify-db \
  -e POSTGRES_DB=eventify \
  -e POSTGRES_USER=eventify \
  -e POSTGRES_PASSWORD=eventify \
  -p 5432:5432 postgres:16
```

### 3️⃣ Uygulamayı çalıştırın

```bash
mvn spring-boot:run
```

Uygulama 👉 **http://localhost:8080** adresinde açılır.

### 4️⃣ Testleri çalıştırın

```bash
mvn test              # Unit testler
mvn verify            # Unit + Integration testler
mvn verify -Pe2e      # + Selenium E2E testleri
```

### 5️⃣ AI Test Ajanını hazırlayın

1. [console.groq.com](https://console.groq.com) adresinden ücretsiz bir API anahtarı oluşturun.
2. Anahtarı ve modeli ortam değişkeni olarak tanımlayın:

```bash
# macOS / Linux
export LLM_API_KEY="anahtarınız"
export LLM_MODEL="groq-konsolundaki-model-adı"

# Windows (PowerShell)
$env:LLM_API_KEY="anahtarınız"
$env:LLM_MODEL="groq-konsolundaki-model-adı"
```

3. Jenkins'te anahtarı **Manage Jenkins → Credentials** altında `llm-api-key` kimliğiyle *Secret text* olarak ekleyin; pipeline bu değeri `withCredentials` ile okur.

> Yerel model kullanmak isterseniz `LLM_BASE_URL=http://localhost:11434/v1` tanımlayıp Ollama'yı çalıştırmanız yeterlidir.

### 6️⃣ Jenkins pipeline'ını bağlayın

1. **New Item → Pipeline** oluşturun.
2. **Pipeline script from SCM** seçip bu deponun URL'sini girin, branch olarak `main` belirtin.
3. **Build Triggers → Poll SCM** alanına `* * * * *` yazın (Jenkins depoyu dakikada bir kontrol eder).
4. Kaydedin; bundan sonraki her `git push` pipeline'ı otomatik başlatır.

### 👤 Demo Hesapları

| Rol | E-posta | Şifre |
|---|---|---|
| 👑 ADMIN | `admin@eventify.local` | `Admin123!` |
| 🎤 ORGANIZER | `organizer@eventify.local` | `Organizer123!` |
| 🎫 USER | `user@eventify.local` | `User123!` |

> [!WARNING]
> Bu hesaplar yalnızca **yerel geliştirme ve demo** amacıyla başlangıç verisi (seed) olarak oluşturulur.

---

<a name="yol-haritasi"></a>
## 🗺️ Yol Haritası

**Faz 0 – Planlama**
- [x] Proje konusunun belirlenmesi ve GitHub deposunun oluşturulması
- [x] README ve proje kapsamının dokümante edilmesi

**Faz 1 – Altyapı ve Kimlik (M1)**
- [ ] Spring Boot proje iskeleti ve veritabanı bağlantısı
- [ ] Spring Security ile kayıt, giriş ve çıkış
- [ ] ADMIN / ORGANIZER / USER rolleri ve yetkilendirme kuralları
- [ ] İlk Jenkinsfile (Build + Unit Test)

**Faz 2 – Etkinlik, Bilet ve Rezervasyon (M2, M3)**
- [ ] Etkinlik, kategori, sanatçı ve mekan yönetimi
- [ ] Koltuk seçimi, geçici ayırma ve satın alma akışı
- [ ] İlgili unit testler

**Faz 3 – Takip, Bildirim ve Integration Testleri (M4)**
- [ ] Sanatçı/kategori takibi, bildirimler ve kişisel akış
- [ ] Integration testlerinin yazılması

**Faz 4 – E2E ve Pipeline'ın Tamamlanması**
- [ ] Selenium E2E senaryoları
- [ ] Integration, E2E ve Deploy aşamalarının pipeline'a eklenmesi
- [ ] Başarısız pipeline senaryosunun denenmesi

**Faz 5 – AI Test Ajanları ve Sunum**
- [ ] LLM API (Groq) bağlantısı ve Genel AI Test Ajanı
- [ ] Fonksiyonel ve Güvenlik Test Ajanları
- [ ] AI aşamasının pipeline'a eklenmesi ve raporlama
- [ ] Demo ve sunum hazırlığı

---

<a name="commit"></a>
## 📝 Commit Kuralları

Bu projede [Conventional Commits](https://www.conventionalcommits.org/) standardı kullanılmaktadır.

| Önek | Kullanım | Örnek |
|---|---|---|
| `feat` | Yeni özellik | `feat(ticket): koltuk için 10 dakikalık geçici ayırma eklendi` |
| `test` | Test ekleme / güncelleme | `test(event): EventService için parametrik birim testleri yazıldı` |
| `fix` | Hata düzeltme | `fix(auth): kilitli hesabın giriş yapabilmesi engellendi` |
| `ci` | Pipeline değişiklikleri | `ci: Selenium E2E aşaması Jenkinsfile'a eklendi` |
| `docs` | Dokümantasyon | `docs: README'ye kurulum adımları eklendi` |
| `refactor` | Davranışı değiştirmeyen düzenleme | `refactor(user): doğrulama mantığı ayrı sınıfa taşındı` |
| `chore` | Yapılandırma, bağımlılık | `chore: Selenium bağımlılığı pom.xml'e eklendi` |

Commit mesajları kısa bir başlık ve **ne yapıldığını, neden yapıldığını ve nasıl test edildiğini** açıklayan bir gövdeden oluşur. İlgili issue numarası (`Closes #12`) mesajın sonunda belirtilir.

---

<div align="center">

### 🎓 YDG – Yazılım Doğrulama ve Geçerleme · Dönem Sonu Projesi

**2026–2027 Güz Dönemi**

Geliştirici: **&lt;Ad Soyad&gt;** · Öğrenci No: **&lt;Numara&gt;**

<sub>⭐ eventify — her commit test edilir, her deploy doğrulanır.</sub>

</div>
