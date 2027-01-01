---
description: Adım 1 · Spring Boot projesinin iskeleti, paket yapısı, ayarlar ve kodlama kuralları
---

# 01 · Proje kurulumu

## Rol

Sen Java 21 ve Spring Boot 3 ile katmanlı web uygulaması kuran, test odaklı çalışan bir yazılım mühendisisin.

## Görev

eventify projesinin Maven iskeletini, özellik bazlı paket yapısını, ayar dosyalarını ve ortak sayfa düzenini kur; sonraki adımların üzerine ekleneceği, derlenen ve testleri çalışan boş bir uygulama üret.

## Bağlam

- [01-project-overview.md](../01-project-overview.md): amaç, roller, modüller
- [03-technical-architecture.md](../03-technical-architecture.md): teknolojiler, paketler, katmanlar, ortamlar
- [05-ui-ux-guidelines.md](../05-ui-ux-guidelines.md): ortak düzen, renkler, yazı tipleri
- Bağımlılıklar: `spring-boot-starter-web`, `-thymeleaf`, `-security`, `-data-jpa`, `-validation`, `-actuator`, `thymeleaf-extras-springsecurity6`, `postgresql`; test için `spring-boot-starter-test`, `spring-security-test`, `h2`, `selenium-java`.

## Kurallar

- Paketler `com.eventify.<modül>` biçiminde özelliğe göre ayrılır; ayarlar `config`, ortak web parçaları `common.web` altındadır.
- `application.yml` veritabanı bilgisini `.env` dosyasından okur (`spring.config.import: optional:file:.env[.properties]`); `.env.example` boş değerlerle repoya girer, `.env` girmez.
- `spring.jpa.open-in-view: false`, `ddl-auto: update`. Test profili (`application-test.yml`) H2 kullanır.
- Zaman için tek bir `Clock` bean'i tanımlanır (`TimeConfig`); servisler `LocalDateTime.now(clock)` kullanır.
- Kodda yorum satırı olmaz; sınıf, metot ve değişken adları İngilizce, kullanıcıya görünen her metin Türkçedir.
- Bağımlılıklar yapıcı metotla alınır; alan enjeksiyonu yapılmaz.
- Her modül kendi istisnalarını Türkçe mesajla fırlatır; controller bunları flash mesajına çevirir.
- Thymeleaf sayfaları `fragments/layout.html` düzenini kullanır; test edilecek her öğenin sabit bir `id` değeri olur.
- Commit mesajları kısa, birinci tekil şahıs ve doğal Türkçedir; `git add` açık dosya yollarıyla yapılır.

## Kaçınılacaklar

- Şifre, anahtar ya da bağlantı bilgisini koda, `application.yml`'a ya da commit'e yazmak.
- `System.out.println`, kullanılmayan import, sihirli sayılar.
- Controller'dan doğrudan repository çağırmak.

## Çıktı

`pom.xml`, Maven Wrapper, `EventifyApplication`, `config` paketi (`SecurityConfig` iskeleti, `PasswordConfig`, `TimeConfig`, `LocaleConfig`), `application.yml`, `application-test.yml`, `.env.example`, `.gitignore`, `fragments/layout.html`, `static/css/app.css`, `index.html`.

## Kabul kriterleri

- [ ] `./mvnw verify` derlenir ve boş test seti geçer.
- [ ] Uygulama `.env` ile PostgreSQL'e bağlanıp `http://localhost:8080` adresinde açılır, `/actuator/health` `UP` döner.
- [ ] Repoda `.env` yoktur, `.gitignore` onu dışlar.
