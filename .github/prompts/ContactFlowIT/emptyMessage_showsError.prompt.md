---
description: "D-01 · Boş mesaj gönderilemez, formda hata gösterilir"
---

# ContactFlowIT · emptyMessage_showsError

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`ContactFlowIT` sınıfına `emptyMessage_showsError` adlı test metodunu yaz. Test şunu doğrular: **Boş mesaj gönderilemez, formda hata gösterilir**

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
- **When** mesaj alanı boş bırakılarak `POST /iletisim` gönderilir
- **Then**
  - `form` modelinde `message` alan hatası olur
  - mesaj kaydedilmez

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Boş mesaj gönderilemez, formda hata gösterilir")` ve `@Tag("D-01")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`ContactFlowIT` sınıfına eklenecek tek bir `emptyMessage_showsError` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=ContactFlowIT#emptyMessage_showsError'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
