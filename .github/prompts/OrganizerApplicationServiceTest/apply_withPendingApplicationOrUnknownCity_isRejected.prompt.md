---
description: "F-21 · Bekleyen başvurusu olan müşteri ikinci kez başvuramaz, listede olmayan il kabul edilmez"
---

# OrganizerApplicationServiceTest · apply_withPendingApplicationOrUnknownCity_isRejected

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`OrganizerApplicationServiceTest` sınıfına `apply_withPendingApplicationOrUnknownCity_isRejected` adlı test metodunu yaz. Test şunu doğrular: **Bekleyen başvurusu olan müşteri ikinci kez başvuramaz, listede olmayan il kabul edilmez**

## Bağlam

- **F-21 · Organizatör başvurusu:** Müşteri Hesabım sayfasından organizasyon adı, telefon (05xx xxx xx xx), 81 il listesinden il, isteğe bağlı web adresi ve 30-1000 karakterlik açıklamayla organizatör olmak için başvurur. Aynı anda tek bekleyen başvurusu olabilir; organizatör ve admin başvuramaz. Admin onaylarsa kullanıcı organizatör olur ve açık oturumu kapanır. Admin reddederse en az 10 karakterlik gerekçe yazar, müşteri gerekçeyi görür ve yeniden başvurabilir. Sonuçlanmış başvuru yeniden karara bağlanamaz.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.OrganizerApplicationService`
- Test dosyası: `src/test/java/com/eventify/unit/OrganizerApplicationServiceTest.java`
- Sınıftaki hazırlık: `OrganizerApplicationRepository`, `UserRepository` ve `UserSessions` taklit edilir. Saat 2 Ocak 2027 12:00 (İstanbul) olarak sabittir. Müşteri Deniz Kaya (`musteri@eventify.local`, 7 numara, `USER`) depoda vardır; `form(il, web)` yardımcısı "Kıyı Organizasyon" adlı, `0555 123 45 67` telefonlu, 30 karakterden uzun açıklamalı bir başvuru formu üretir; `pending()` yardımcısı 3 numaralı bekleyen başvuruyu depoya koyar.

## Senaryo

- **Given** müşterinin bekleyen başvurusu var
- **When** müşteri başvurur; ardından bekleyen başvuru kalkmışken il olarak "Atlantis" yazarak başvurur
- **Then**
  - ilk istekte "Değerlendirmede olan bir başvurun zaten var." mesajlı `ApplicationException` fırlatılır
  - listede olmayan il için de `ApplicationException` fırlatılır
  - hiçbir başvuru kaydedilmez

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Bekleyen başvurusu olan müşteri ikinci kez başvuramaz, listede olmayan il kabul edilmez")` ve `@Tag("F-21")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`OrganizerApplicationServiceTest` sınıfına eklenecek tek bir `apply_withPendingApplicationOrUnknownCity_isRejected` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=OrganizerApplicationServiceTest#apply_withPendingApplicationOrUnknownCity_isRejected` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
