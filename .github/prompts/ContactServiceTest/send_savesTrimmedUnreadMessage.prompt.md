---
description: "D-01 · Mesaj boşlukları temizlenip okunmamış olarak kaydedilir"
---

# ContactServiceTest · send_savesTrimmedUnreadMessage

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`ContactServiceTest` sınıfına `send_savesTrimmedUnreadMessage` adlı test metodunu yaz. Test şunu doğrular: **Mesaj boşlukları temizlenip okunmamış olarak kaydedilir**

## Bağlam

- **D-01 · İletişim formu:** Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Gönderilince form yerine "Mesajın iletildi" onay paneli çıkar. Admin mesajları okur ve okundu olarak işaretler.
- Modül belgesi: [docs/modules/contact-support.md](../../../docs/modules/contact-support.md)
- Geliştirme prompt'u: [docs/prompts/08-contact-support.md](../../../docs/prompts/08-contact-support.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.contact.ContactService`
- Test dosyası: `src/test/java/com/eventify/unit/ContactServiceTest.java`
- Sınıftaki hazırlık: `ContactMessageRepository` taklit edilir, servis `@InjectMocks` ile kurulur.

## Senaryo

- **Given** `save` verilen mesajı geri döner
- **When** alanları boşluklu ve e-postası büyük harfli bir `ContactRequest` ile `send` çağrılır
- **Then**
  - ad "Ayşe Yılmaz", e-posta "ayse@mail.com", konu "Bilet iadesi" olarak kırpılıp kaydedilir
  - mesaj okunmamış olarak kaydedilir

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Mesaj boşlukları temizlenip okunmamış olarak kaydedilir")` ve `@Tag("D-01")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`ContactServiceTest` sınıfına eklenecek tek bir `send_savesTrimmedUnreadMessage` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=ContactServiceTest#send_savesTrimmedUnreadMessage` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
