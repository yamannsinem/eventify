---
description: "F-21, G-07 · Onaylanan başvuruda kullanıcı organizatör olur ve açık oturumu kapatılır"
---

# OrganizerApplicationServiceTest · approve_makesUserOrganizer_andEndsSessions

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`OrganizerApplicationServiceTest` sınıfına `approve_makesUserOrganizer_andEndsSessions` adlı test metodunu yaz. Test şunu doğrular: **Onaylanan başvuruda kullanıcı organizatör olur ve açık oturumu kapatılır**

## Bağlam

- **F-21 · Organizatör başvurusu:** Müşteri Hesabım sayfasından organizasyon adı, telefon (05xx xxx xx xx), 81 il listesinden il, isteğe bağlı web adresi ve 30-1000 karakterlik açıklamayla organizatör olmak için başvurur. Aynı anda tek bekleyen başvurusu olabilir; organizatör ve admin başvuramaz. Admin onaylarsa kullanıcı organizatör olur ve açık oturumu kapanır. Admin reddederse en az 10 karakterlik gerekçe yazar, müşteri gerekçeyi görür ve yeniden başvurabilir. Sonuçlanmış başvuru yeniden karara bağlanamaz.
- **G-07 · Güvenlik:** Admin bir kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde o kullanıcının açık oturumları hemen kapanır; kullanıcı bir sonraki istekte `302 /login?expired` alır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.OrganizerApplicationService`
- Test dosyası: `src/test/java/com/eventify/unit/OrganizerApplicationServiceTest.java`
- Sınıftaki hazırlık: `OrganizerApplicationRepository`, `UserRepository` ve `UserSessions` taklit edilir. Saat 2 Ocak 2027 12:00 (İstanbul) olarak sabittir. Müşteri Deniz Kaya (`musteri@eventify.local`, 7 numara, `USER`) depoda vardır; `form(il, web)` yardımcısı "Kıyı Organizasyon" adlı, `0555 123 45 67` telefonlu, 30 karakterden uzun açıklamalı bir başvuru formu üretir; `pending()` yardımcısı 3 numaralı bekleyen başvuruyu depoya koyar.

## Senaryo

- **Given** 3 numaralı bekleyen başvuru müşteriye ait
- **When** admin `approve(3L)` çağırır
- **Then**
  - müşterinin rolü `ORGANIZER` olur ve kullanıcı kaydedilir
  - başvuru `APPROVED` olur, karar zamanı sabit saate eşittir
  - müşterinin açık oturumları `UserSessions.end` ile kapatılır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Onaylanan başvuruda kullanıcı organizatör olur ve açık oturumu kapatılır")` ve `@Tag("F-21")` `@Tag("G-07")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`OrganizerApplicationServiceTest` sınıfına eklenecek tek bir `approve_makesUserOrganizer_andEndsSessions` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=OrganizerApplicationServiceTest#approve_makesUserOrganizer_andEndsSessions` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
