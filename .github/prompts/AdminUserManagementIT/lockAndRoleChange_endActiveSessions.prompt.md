---
description: "G-07 · Kilitlenen ve rolü değiştirilen kullanıcının açık oturumu hemen kapanır"
---

# AdminUserManagementIT · lockAndRoleChange_endActiveSessions

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`AdminUserManagementIT` sınıfına `lockAndRoleChange_endActiveSessions` adlı test metodunu yaz. Test şunu doğrular: **Kilitlenen ve rolü değiştirilen kullanıcının açık oturumu hemen kapanır**

## Bağlam

- **G-07 · Güvenlik:** Admin bir kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde o kullanıcının açık oturumları hemen kapanır; kullanıcı bir sonraki istekte `302 /login?expired` alır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/admin/users · AdminUserController + AdminUserService`
- Test dosyası: `src/test/java/com/eventify/integration/AdminUserManagementIT.java`
- Sınıftaki hazırlık: H2 üzerinde admin `admin@eventify.local` ve müşteri Ali Veli (`ali@mail.com`) vardır.

## Senaryo

- **Given** bir müşteri ve bir organizatör gerçek giriş formuyla giriş yapmış, oturumlarıyla `/me` ve `/organizer` sayfaları `200` dönüyor
- **When** admin müşteriyi kilitler ve organizatörün rolünü `USER` yapar
- **Then**
  - iki işlem de `302 /admin/users` döner
  - müşterinin oturumuyla `/me` isteği `302 /login?expired` döner
  - organizatörün eski oturumuyla `/organizer` isteği `302 /login?expired` döner

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Kilitlenen ve rolü değiştirilen kullanıcının açık oturumu hemen kapanır")` ve `@Tag("G-07")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`AdminUserManagementIT` sınıfına eklenecek tek bir `lockAndRoleChange_endActiveSessions` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=AdminUserManagementIT#lockAndRoleChange_endActiveSessions'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
