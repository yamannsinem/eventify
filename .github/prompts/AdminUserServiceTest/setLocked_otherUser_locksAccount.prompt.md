---
description: "F-05 · Admin başka bir kullanıcıyı kilitleyebilir"
---

# AdminUserServiceTest · setLocked_otherUser_locksAccount

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AdminUserServiceTest` sınıfına `setLocked_otherUser_locksAccount` adlı test metodunu yaz. Test şunu doğrular: **Admin başka bir kullanıcıyı kilitleyebilir**

## Bağlam

- **F-05 · Kullanıcı yönetimi:** Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez.
- Modül belgesi: [docs/modules/role-management.md](../../../docs/modules/role-management.md)
- Geliştirme prompt'u: [docs/prompts/05-role-management.md](../../../docs/prompts/05-role-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.AdminUserService`
- Test dosyası: `src/test/java/com/eventify/unit/AdminUserServiceTest.java`
- Sınıftaki hazırlık: `UserRepository` ve `AuditService` taklit edilir, servis `@InjectMocks` ile kurulur. İşlemi yapan admin `admin@eventify.local`.

## Senaryo

- **Given** 5 numaralı kullanıcı Ali depoda var
- **When** admin `setLocked(5L, true, ADMIN_EMAIL)` çağırır
- **Then**
  - Ali'nin hesabı kilitli olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Admin başka bir kullanıcıyı kilitleyebilir")` ve `@Tag("F-05")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AdminUserServiceTest` sınıfına eklenecek tek bir `setLocked_otherUser_locksAccount` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AdminUserServiceTest#setLocked_otherUser_locksAccount` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
