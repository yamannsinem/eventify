---
description: "D-01 · Admin mesajı okundu olarak işaretleyebilir"
---

# ContactServiceTest · markAsRead_setsReadTrue

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`ContactServiceTest` sınıfına `markAsRead_setsReadTrue` adlı test metodunu yaz. Test şunu doğrular: **Admin mesajı okundu olarak işaretleyebilir**

## Bağlam

- **D-01 · İletişim formu:** Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Gönderilince form yerine "Mesajın iletildi" onay paneli çıkar. Admin mesajları okur ve okundu olarak işaretler.
- Modül belgesi: [docs/modules/contact-support.md](../../../docs/modules/contact-support.md)
- Geliştirme prompt'u: [docs/prompts/08-contact-support.md](../../../docs/prompts/08-contact-support.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.contact.ContactService`
- Test dosyası: `src/test/java/com/eventify/unit/ContactServiceTest.java`
- Sınıftaki hazırlık: `ContactMessageRepository` taklit edilir, servis `@InjectMocks` ile kurulur.

## Senaryo

- **Given** 7 numaralı okunmamış mesaj depoda var
- **When** `markAsRead(7L)` çağrılır
- **Then**
  - mesaj okundu olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Admin mesajı okundu olarak işaretleyebilir")` ve `@Tag("D-01")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`ContactServiceTest` sınıfına eklenecek tek bir `markAsRead_setsReadTrue` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=ContactServiceTest#markAsRead_setsReadTrue` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
