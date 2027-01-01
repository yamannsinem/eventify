---
description: "D-01 · Giriş yapmamış ziyaretçi mesaj gönderebilir, mesaj veritabanına kaydedilir"
---

# ContactFlowIT · visitor_sendsMessage

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`ContactFlowIT` sınıfına `visitor_sendsMessage` adlı test metodunu yaz. Test şunu doğrular: **Giriş yapmamış ziyaretçi mesaj gönderebilir, mesaj veritabanına kaydedilir**

## Bağlam

- **D-01 · İletişim formu:** Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Admin mesajları okur ve okundu olarak işaretler.
- Modül belgesi: [docs/modules/contact-support.md](../../../docs/modules/contact-support.md)
- Geliştirme prompt'u: [docs/prompts/12-contact-support.md](../../../docs/prompts/12-contact-support.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/iletisim, /admin/messages · ContactController + AdminMessageController`
- Test dosyası: `src/test/java/com/eventify/integration/ContactFlowIT.java`
- Sınıftaki hazırlık: Her test boş bir mesaj tablosuyla başlar.

## Senaryo

- **Given** giriş yapmamış ziyaretçi
- **When** `POST /iletisim` geçerli alanlarla gönderilir
- **Then**
  - `302 /iletisim` döner
  - veritabanında 1 mesaj olur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Giriş yapmamış ziyaretçi mesaj gönderebilir, mesaj veritabanına kaydedilir")` ve `@Tag("D-01")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`ContactFlowIT` sınıfına eklenecek tek bir `visitor_sendsMessage` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=ContactFlowIT#visitor_sendsMessage'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
