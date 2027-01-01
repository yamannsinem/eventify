---
description: "G-07 · Yalnızca seçilen kullanıcının bütün açık oturumları sonlandırılır"
---

# UserSessionsTest · end_expiresOnlyThatUsersSessions

## Rol

Sen güvenlik bileşenlerini taklit nesne kullanmadan, gerçek nesnelerle birim seviyesinde test eden bir test mühendisisin.

## Görev

`UserSessionsTest` sınıfına `end_expiresOnlyThatUsersSessions` adlı test metodunu yaz. Test şunu doğrular: **Yalnızca seçilen kullanıcının bütün açık oturumları sonlandırılır**

## Bağlam

- **G-07 · Güvenlik:** Admin bir kullanıcıyı kilitlediğinde ya da rolünü değiştirdiğinde o kullanıcının açık oturumları hemen kapanır; kullanıcı bir sonraki istekte `302 /login?expired` alır.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.UserSessions`
- Test dosyası: `src/test/java/com/eventify/unit/UserSessionsTest.java`
- Sınıftaki hazırlık: Taklit nesne yoktur. Gerçek bir `SessionRegistryImpl` kullanılır, Spring bağlamı açılmaz.

## Senaryo

- **Given** kayıtta Ali'nin iki, Ayşe'nin bir açık oturumu var
- **When** `end("ALI@mail.com")` çağrılır
- **Then**
  - 2 oturum sonlandırıldı döner
  - Ali'nin iki oturumu da süresi dolmuş olur
  - Ayşe'nin oturumu açık kalır

## Kurallar

- Taklit nesne kullanılmaz; sınıf gerçek nesnelerle kurulur (zaman için elle ilerletilen bir `Clock`, oturumlar için gerçek `SessionRegistryImpl`).
- Spring bağlamı açılmaz; test yalnızca sınıfın kendi kuralını doğrular.
- Sınır değerler (4. ve 5. deneme, 14. ve 15. dakika) ayrı ayrı doğrulanır.
- Metoda `@DisplayName("Yalnızca seçilen kullanıcının bütün açık oturumları sonlandırılır")` ve `@Tag("G-07")` ekle.

## Kaçınılacaklar

- `Thread.sleep` ile gerçekten beklemek; zaman `Clock` ile ileri alınır.
- Spring bağlamı açmak ya da veritabanı kullanmak.
- Başka kullanıcının durumunu etkileyen bir yan etkiyi doğrulamadan bırakmak.
- Kodda yorum satırı.

## Çıktı

`UserSessionsTest` sınıfına eklenecek tek bir `end_expiresOnlyThatUsersSessions` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=UserSessionsTest#end_expiresOnlyThatUsersSessions` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
