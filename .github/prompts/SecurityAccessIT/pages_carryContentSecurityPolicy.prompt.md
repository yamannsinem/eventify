---
description: "G-08 · Her sayfa içerik güvenlik politikası (CSP) ile gelir: yalnızca kendi sitesinden betik, dış siteye form ve çerçeveleme yok"
---

# SecurityAccessIT · pages_carryContentSecurityPolicy

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`SecurityAccessIT` sınıfına `pages_carryContentSecurityPolicy` adlı test metodunu yaz. Test şunu doğrular: **Her sayfa içerik güvenlik politikası (CSP) ile gelir: yalnızca kendi sitesinden betik, dış siteye form ve çerçeveleme yok**

## Bağlam

- **G-08 · Güvenlik:** Her cevap içerik güvenlik politikası (CSP) başlığı taşır: betik yalnızca sitenin kendi dosyalarından yüklenir, satır içi betik yoktur, formlar yalnızca siteye gönderilir, site başka bir sitede çerçeve içinde açılamaz.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `SecurityConfig · adres yetkileri ve CSRF koruması`
- Test dosyası: `src/test/java/com/eventify/integration/SecurityAccessIT.java`
- Sınıftaki hazırlık: H2 üzerinde `test@eventify.local` kullanıcısı kayıtlıdır; rol her istekte `with(user(...).roles(...))` ile verilir, `ANONIM` satırlarında kullanıcı verilmez.

## Senaryo

- **Given** giriş yapılmamış
- **When** `GET /login` istenir
- **Then**
  - `Content-Security-Policy` başlığında `script-src 'self'`, `frame-ancestors 'none'` ve `form-action 'self'` vardır
  - `Referrer-Policy` `strict-origin-when-cross-origin` olur
  - sayfada satır içi `<script>` bulunmaz

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Her sayfa içerik güvenlik politikası (CSP) ile gelir: yalnızca kendi sitesinden betik, dış siteye form ve çerçeveleme yok")` ve `@Tag("G-08")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`SecurityAccessIT` sınıfına eklenecek tek bir `pages_carryContentSecurityPolicy` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=SecurityAccessIT#pages_carryContentSecurityPolicy'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
