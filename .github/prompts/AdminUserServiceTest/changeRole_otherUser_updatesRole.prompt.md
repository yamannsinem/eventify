---
description: "F-05, F-25 · Admin başka bir kullanıcının rolünü değiştirebilir ve işlem kayda geçer"
---

# AdminUserServiceTest · changeRole_otherUser_updatesRole

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AdminUserServiceTest` sınıfına `changeRole_otherUser_updatesRole` adlı test metodunu yaz. Test şunu doğrular: **Admin başka bir kullanıcının rolünü değiştirebilir ve işlem kayda geçer**

## Bağlam

- **F-05 · Kullanıcı yönetimi:** Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez.
- **F-25 · İşlem kaydı:** Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez.
- Modül belgesi: [docs/modules/role-management.md](../../../docs/modules/role-management.md)
- Geliştirme prompt'u: [docs/prompts/05-role-management.md](../../../docs/prompts/05-role-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.AdminUserService`
- Test dosyası: `src/test/java/com/eventify/unit/AdminUserServiceTest.java`
- Sınıftaki hazırlık: `UserRepository` ve `AuditService` taklit edilir, servis `@InjectMocks` ile kurulur. İşlemi yapan admin `admin@eventify.local`.

## Senaryo

- **Given** 5 numaralı kullanıcı Ali (`ali@mail.com`, `USER`) depoda var
- **When** admin `changeRole(5L, Role.ORGANIZER, ADMIN_EMAIL)` çağırır
- **Then**
  - Ali'nin rolü `ORGANIZER` olur
  - `auditService.record(ADMIN_EMAIL, ROLE_CHANGED, "ali@mail.com: USER → ORGANIZER")` çağrılır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Admin başka bir kullanıcının rolünü değiştirebilir ve işlem kayda geçer")` ve `@Tag("F-05")` `@Tag("F-25")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AdminUserServiceTest` sınıfına eklenecek tek bir `changeRole_otherUser_updatesRole` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AdminUserServiceTest#changeRole_otherUser_updatesRole` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
