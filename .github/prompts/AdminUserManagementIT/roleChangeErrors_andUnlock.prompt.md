---
description: "F-05 · Admin kendi rolünü ve olmayan kullanıcıyı değiştiremez, kilitli hesabın kilidini açabilir"
---

# AdminUserManagementIT · roleChangeErrors_andUnlock

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AdminUserManagementIT` sınıfına `roleChangeErrors_andUnlock` adlı test metodunu yaz. Test şunu doğrular: **Admin kendi rolünü ve olmayan kullanıcıyı değiştiremez, kilitli hesabın kilidini açabilir**

## Bağlam

- **F-05 · Kullanıcı yönetimi:** Admin kullanıcıların rolünü değiştirir, hesaplarını kilitler veya açar. Admin kendi hesabının rolünü değiştiremez ve kendini kilitleyemez.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/admin/users · AdminUserController + AdminUserService`
- Test dosyası: `src/test/java/com/eventify/integration/AdminUserManagementIT.java`
- Sınıftaki hazırlık: H2 üzerinde admin `admin@eventify.local` ve müşteri Ali Veli (`ali@mail.com`) vardır.

## Senaryo

- **Given** admin giriş yapmış, Ali Veli'nin hesabı kilitli
- **When** admin kendi rolünü `USER` yapmaya, sonra 999999 numaralı olmayan kullanıcının rolünü değiştirmeye çalışır; en son Ali'nin kilidini açar
- **Then**
  - kendi rolünde `302 /admin/users` ve hata mesajı gelir, rolü `ADMIN` kalır
  - olmayan kullanıcıda hata mesajı 999999 numarasını içerir
  - kilit açılınca "ali@mail.com hesabının kilidi açıldı." mesajı gelir ve hesap kilitsiz olur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Admin kendi rolünü ve olmayan kullanıcıyı değiştiremez, kilitli hesabın kilidini açabilir")` ve `@Tag("F-05")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AdminUserManagementIT` sınıfına eklenecek tek bir `roleChangeErrors_andUnlock` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminUserManagementIT#roleChangeErrors_andUnlock'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
