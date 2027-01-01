---
description: "F-25 · 300 karakterden uzun ayrıntı kısaltılarak saklanır"
---

# AuditServiceTest · auditLog_truncatesLongDetail

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AuditServiceTest` sınıfına `auditLog_truncatesLongDetail` adlı test metodunu yaz. Test şunu doğrular: **300 karakterden uzun ayrıntı kısaltılarak saklanır**

## Bağlam

- **F-25 · İşlem kaydı:** Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez.
- Modül belgesi: [docs/modules/reporting.md](../../../docs/modules/reporting.md)
- Geliştirme prompt'u: [docs/prompts/11-reporting.md](../../../docs/prompts/11-reporting.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.audit.AuditService`
- Test dosyası: `src/test/java/com/eventify/unit/AuditServiceTest.java`
- Sınıftaki hazırlık: `AuditLogRepository` ve `UserRepository` taklit edilir. Saat `Clock.fixed` ile 22 Aralık 2026 12:00 (Europe/Istanbul) olarak sabitlenir, servis yapıcıyla kurulur.

## Senaryo

- **Given** 350 karakterlik bir ayrıntı metni
- **When** bu ayrıntıyla `new AuditLog(admin, CATEGORY_CREATED, ayrıntı, NOW)` oluşturulur
- **Then**
  - saklanan ayrıntı 300 karakter olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("300 karakterden uzun ayrıntı kısaltılarak saklanır")` ve `@Tag("F-25")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AuditServiceTest` sınıfına eklenecek tek bir `auditLog_truncatesLongDetail` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AuditServiceTest#auditLog_truncatesLongDetail` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
