---
description: "F-25 · İşlem kaydı admini, işlemi, ayrıntıyı ve zamanı saklar"
---

# AuditServiceTest · record_savesActorActionAndTime

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AuditServiceTest` sınıfına `record_savesActorActionAndTime` adlı test metodunu yaz. Test şunu doğrular: **İşlem kaydı admini, işlemi, ayrıntıyı ve zamanı saklar**

## Bağlam

- **F-25 · İşlem kaydı:** Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez.
- Modül belgesi: [docs/modules/reporting.md](../../../docs/modules/reporting.md)
- Geliştirme prompt'u: [docs/prompts/11-reporting.md](../../../docs/prompts/11-reporting.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.audit.AuditService`
- Test dosyası: `src/test/java/com/eventify/unit/AuditServiceTest.java`
- Sınıftaki hazırlık: `AuditLogRepository` ve `UserRepository` taklit edilir. Saat `Clock.fixed` ile 22 Aralık 2026 12:00 (Europe/Istanbul) olarak sabitlenir, servis yapıcıyla kurulur.

## Senaryo

- **Given** `admin@eventify.local` adresli admin depoda var
- **When** `record(ADMIN, USER_LOCKED, "ali@mail.com")` çağrılır
- **Then**
  - kaydedilen `AuditLog` yakalanır (`ArgumentCaptor`)
  - işlemi yapan admin, işlem türü `USER_LOCKED`, ayrıntı "ali@mail.com" ve zaman sabit saat (`NOW`) olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("İşlem kaydı admini, işlemi, ayrıntıyı ve zamanı saklar")` ve `@Tag("F-25")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AuditServiceTest` sınıfına eklenecek tek bir `record_savesActorActionAndTime` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AuditServiceTest#record_savesActorActionAndTime` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
