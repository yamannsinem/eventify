---
description: "D-01 · Giriş yapan kullanıcının adı ve e-postası forma hazır gelir, 10 karakterden kısa mesaj gönderilmez"
---

# ContactFlowIT · contactForm_prefilledForMember_andShortMessageRejected

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`ContactFlowIT` sınıfına `contactForm_prefilledForMember_andShortMessageRejected` adlı test metodunu yaz. Test şunu doğrular: **Giriş yapan kullanıcının adı ve e-postası forma hazır gelir, 10 karakterden kısa mesaj gönderilmez**

## Bağlam

- **D-01 · İletişim formu:** Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Gönderilince form yerine "Mesajın iletildi" onay paneli çıkar. Admin mesajları okur ve okundu olarak işaretler.
- Modül belgesi: [docs/modules/contact-support.md](../../../docs/modules/contact-support.md)
- Geliştirme prompt'u: [docs/prompts/08-contact-support.md](../../../docs/prompts/08-contact-support.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/iletisim, /admin/messages · ContactController + AdminMessageController`
- Test dosyası: `src/test/java/com/eventify/integration/ContactFlowIT.java`
- Sınıftaki hazırlık: Her test boş bir mesaj tablosuyla başlar; üye kullanıcı gereken testte `ayse@mail.com` adresli "Ayşe Yılmaz" test içinde kaydedilir.

## Senaryo

- **Given** Ayşe Yılmaz kayıtlı ve giriş yapmış
- **When** `GET /iletisim` açılır; sonra 9 karakterlik "Kısa yazı" mesajıyla `POST /iletisim` gönderilir
- **Then**
  - formda ad ve e-posta Ayşe'nin bilgileriyle hazır gelir
  - kısa mesajda sayfa `200` ve "Mesaj 10 ile 2000 karakter arasında olmalıdır" gösterir
  - mesaj kaydedilmez

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Giriş yapan kullanıcının adı ve e-postası forma hazır gelir, 10 karakterden kısa mesaj gönderilmez")` ve `@Tag("D-01")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`ContactFlowIT` sınıfına eklenecek tek bir `contactForm_prefilledForMember_andShortMessageRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=ContactFlowIT#contactForm_prefilledForMember_andShortMessageRejected'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
