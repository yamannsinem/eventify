---
description: "F-05 · BR-11: Admin kendi hesabını kilitleyemez"
---

# AdminUserManagementIT · admin_cannotLockSelf

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AdminUserManagementIT` sınıfına `admin_cannotLockSelf` adlı test metodunu yaz. Test şunu doğrular: **BR-11: Admin kendi hesabını kilitleyemez**

## Bağlam

- **F-05 · Kullanıcı yönetimi:** Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez.
- Modül belgesi: [docs/modules/role-management.md](../../../docs/modules/role-management.md)
- Geliştirme prompt'u: [docs/prompts/05-role-management.md](../../../docs/prompts/05-role-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/admin/users · AdminUserController + AdminUserService`
- Test dosyası: `src/test/java/com/eventify/integration/AdminUserManagementIT.java`
- Sınıftaki hazırlık: H2 üzerinde admin `admin@eventify.local` ve müşteri Ali Veli (`ali@mail.com`) vardır.

## Senaryo

- **Given** admin giriş yapmış
- **When** admin kendi hesabı için `POST /admin/users/{adminId}/lock` gönderir
- **Then**
  - `302 /admin/users` ve `error` flash mesajı döner
  - admin hesabı kilitlenmez

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("BR-11: Admin kendi hesabını kilitleyemez")` ve `@Tag("F-05")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AdminUserManagementIT` sınıfına eklenecek tek bir `admin_cannotLockSelf` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminUserManagementIT#admin_cannotLockSelf'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
