---
description: "F-25 · İşlem türü seçilirse yalnızca o türdeki kayıtlar listelenir"
---

# AuditServiceTest · latest_filtersByAction

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`AuditServiceTest` sınıfına `latest_filtersByAction` adlı test metodunu yaz. Test şunu doğrular: **İşlem türü seçilirse yalnızca o türdeki kayıtlar listelenir**

## Bağlam

- **F-25 · İşlem kaydı:** Admin işlemleri (rol değiştirme, hesap kilitleme ve açma, kategori ekleme ve silme, etkinlik silme, kupon oluşturma, kapatma ve açma, başkasının yorumunu silme) işlem kaydına yazılır: işlemi yapan admin, işlem türü, ayrıntı ve zaman. Admin İşlem kaydı sayfasında son 200 kaydı en yeniden eskiye görür ve işlem türüne göre süzer. Kayıtlar arayüzden silinemez.
- Modül belgesi: [docs/modules/reporting.md](../../../docs/modules/reporting.md)
- Geliştirme prompt'u: [docs/prompts/11-reporting.md](../../../docs/prompts/11-reporting.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.audit.AuditService`
- Test dosyası: `src/test/java/com/eventify/unit/AuditServiceTest.java`
- Sınıftaki hazırlık: `AuditLogRepository` ve `UserRepository` taklit edilir. Saat `Clock.fixed` ile 22 Aralık 2026 12:00 (Europe/Istanbul) olarak sabitlenir, servis yapıcıyla kurulur.

## Senaryo

- **Given** iki depo sorgusu da boş liste döner
- **When** `latest(null)` ve `latest(COUPON_CREATED)` çağrılır
- **Then**
  - türsüz çağrı `findTop200ByOrderByCreatedAtDescIdDesc`, türlü çağrı `findTop200ByActionOrderByCreatedAtDescIdDesc(COUPON_CREATED)` sorgusunu kullanır

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("İşlem türü seçilirse yalnızca o türdeki kayıtlar listelenir")` ve `@Tag("F-25")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`AuditServiceTest` sınıfına eklenecek tek bir `latest_filtersByAction` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=AuditServiceTest#latest_filtersByAction` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
