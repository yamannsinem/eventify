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

eventify; kullanıcıların etkinlik arayıp koltuk seçerek bilet alabildiği, sevdikleri sanatçı ve kategorileri takip edip yeni etkinliklerden haberdar olabildiği bir platformdur. Organizatörler kendi etkinliklerini yönetir, adminler ise tüm sistemi yönetir.

Projenin asıl odağı, bu uygulamayı her commit'te **otomatik testlerden geçiren** ve hata varsa **deploy'u durduran** bir CI/CD altyapısı kurmaktır.

## 👥 Roller

| Rol | Yetkiler |
|---|---|
| 👑 **ADMIN** | Kullanıcı ve rol yönetimi, kategori yönetimi, iletişim mesajları, tüm etkinlikleri görme ve silme, tüm satış raporları |
| 🎤 **ORGANIZER** | Kendi etkinliklerini oluşturma, düzenleme ve silme, sanatçı ve mekan ekleme, kendi satış raporu |
| 🎫 **USER** | Koltuk seçme, bilet satın alma ve iptal etme, Biletlerim, sanatçı/kategori takibi |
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
    E --> F["🤖 AI Agent Test"]
    F --> G["🚀 Local Deploy"]

    B -. hata .-> X["⛔ Deploy YOK"]
    C -. hata .-> X
    D -. hata .-> X
    E -. hata .-> X
    F -. hata .-> X

    style G fill:#2ea44f,color:#fff
    style X fill:#d73a49,color:#fff
```

## 🧪 Testler

| Seviye | Araç | Neyi test eder | Dosya adı |
|---|---|---|---|
| **Unit** | JUnit 5, Mockito | Service sınıfları ve iş kuralları | `*Test.java` |
| **Integration** | Spring Boot Test, MockMvc, H2 | Katmanlar ve veritabanı birlikte, rol bazlı erişim | `*IT.java` |
| **E2E** | Selenium (görünmez Chrome) | Tarayıcı üzerinden kullanıcı senaryoları | `*E2E.java` |
| **AI** | LLM API (Groq) | Klasik testlerin kapsamadığı durumlar | — |

Hangi rolün hangi sayfaya girebileceği `src/test/resources/yetki-matrisi.csv` dosyasında tablo olarak durur, parametrik bir test bu tabloyu satır satır kontrol eder.

## 🤖 AI Test Ajanları

Ajanlar, uygulamanın gereksinimlerini ve mevcut testleri LLM'e analiz ettirip **eksik test senaryoları üretir**, bu senaryoları çalışan uygulama üzerinde dener ve sonuçları raporlar.

- 🧠 **Genel Ajan:** Test kapsamındaki boşlukları bulur, yeni senaryolar üretip çalıştırır.
- ⚙️ **Fonksiyonel Ajan:** İş kurallarını (kapasite, iptal süresi vb.) uç durumlarla zorlar.
- 🛡️ **Güvenlik Ajanı:** Rol yetkilerini ve yetkisiz erişim denemelerini kontrol eder.

LLM'e gönderilen promptlar ve modelin yanıtları her build'de kaydedilir. Varsayılan sağlayıcı **Groq API**'dir; istenirse yerel **Ollama** ile de çalışır.

## ⚙️ Kurulum

Gerekenler: Java 21, PostgreSQL, Google Chrome (Selenium testleri için).

```bash
git clone https://github.com/yamannsinem/eventify.git
cd eventify
cp .env.example .env     # veritabanı ve demo kullanıcı şifrelerini doldur
./mvnw spring-boot:run   # http://localhost:8080
```

`.env` dosyası `.gitignore` içindedir, şifreler repoya yazılmaz. Windows'ta `./mvnw` yerine `.\mvnw.cmd` kullanılır.

```bash
./mvnw verify                                        # unit ve entegrasyon testleri
./mvnw verify -DskipUnitTests=true '-Dit.test=*E2E' # Selenium testleri
```

> AI ajanı için `LLM_API_KEY` ortam değişkeni gerekir. Anahtar repoya yazılmaz.

## 🏗️ Jenkins

Jenkins aynı bilgisayarda çalışır ve repoyu her dakika kontrol eder (Poll SCM). Yeni bir commit görünce `Jenkinsfile`'daki aşamaları sırayla çalıştırır. Bir aşama başarısız olursa sonraki aşamalara geçilmez, eski sürüm çalışmaya devam eder.

| Aşama | Ne yapar |
|---|---|
| Checkout | Kodu GitHub'dan çeker |
| Build | Projeyi derler |
| Unit Test | Birim testlerini çalıştırır, sonuçları raporlar |
| Integration Test | Entegrasyon testlerini çalıştırır, sonuçları raporlar |
| E2E Test | Selenium testlerini çalıştırır, sonuçları raporlar |
| Deploy | Eski sürümü durdurur, yeni jar'ı `C:/eventify-deploy` klasörüne kopyalayıp 8090 portunda başlatır |
| Deploy Kontrol | `/actuator/health` adresi `UP` dönene kadar bekler, 60 saniyede açılmazsa pipeline başarısız olur |

## 🗺️ Yol Haritası

- [x] Proje planı ve README
- [x] Kullanıcı & Kimlik modülü, Spring Security
- [x] Destek ve iletişim sayfaları
- [x] Unit ve Integration testleri
- [x] Selenium E2E testleri
- [x] Jenkins pipeline ve Local Deploy
- [x] Etkinlik & Katalog modülü ve REST API
- [x] Bilet & Rezervasyon modülü ve satış raporu
- [x] Takip & Bildirim modülü
- [ ] AI Test Ajanları

---

<div align="center">

Geliştirici: **Sinem Yaman** · YDG Dönem Sonu Projesi

</div>
