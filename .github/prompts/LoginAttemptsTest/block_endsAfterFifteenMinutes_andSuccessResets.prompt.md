---
description: "G-06 · Engel 15 dakika sonra kalkar, başarılı giriş hatalı deneme sayısını sıfırlar"
---

# LoginAttemptsTest · block_endsAfterFifteenMinutes_andSuccessResets

## Rol

Sen güvenlik bileşenlerini taklit nesne kullanmadan, gerçek nesnelerle birim seviyesinde test eden bir test mühendisisin.

## Görev

`LoginAttemptsTest` sınıfına `block_endsAfterFifteenMinutes_andSuccessResets` adlı test metodunu yaz. Test şunu doğrular: **Engel 15 dakika sonra kalkar, başarılı giriş hatalı deneme sayısını sıfırlar**

## Bağlam

- **G-06 · Güvenlik:** Aynı e-postayla üst üste 5 hatalı giriş yapılırsa o e-postayla 15 dakika giriş yapılamaz (`302 /login?blocked`), doğru şifre de kabul edilmez. Başarılı giriş hatalı deneme sayısını sıfırlar.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.LoginAttempts`
- Test dosyası: `src/test/java/com/eventify/unit/LoginAttemptsTest.java`
- Sınıftaki hazırlık: Taklit nesne yoktur. Saat, testte elle ileri alınabilen bir `Clock` ile 22 Aralık 2026 12:00 (İstanbul) olarak başlar. E-posta `ayse@mail.com`.

## Senaryo

- **Given** `ayse@mail.com` 5 hatalı denemeyle engellenmiş
- **When** saat 14, sonra 15 dakika ileri alınır; ardından 4 hatalı deneme, bir başarılı giriş ve bir hatalı deneme yapılır
- **Then**
  - 14. dakikada engel sürer, 15. dakikada kalkar
  - başarılı giriş sayacı sıfırladığı için son hatalı denemeden sonra e-posta engelli değildir

## Kurallar

- Taklit nesne kullanılmaz; sınıf gerçek nesnelerle kurulur (zaman için elle ilerletilen bir `Clock`, oturumlar için gerçek `SessionRegistryImpl`).
- Spring bağlamı açılmaz; test yalnızca sınıfın kendi kuralını doğrular.
- Sınır değerler (4. ve 5. deneme, 14. ve 15. dakika) ayrı ayrı doğrulanır.
- Metoda `@DisplayName("Engel 15 dakika sonra kalkar, başarılı giriş hatalı deneme sayısını sıfırlar")` ve `@Tag("G-06")` ekle.

## Kaçınılacaklar

- `Thread.sleep` ile gerçekten beklemek; zaman `Clock` ile ileri alınır.
- Spring bağlamı açmak ya da veritabanı kullanmak.
- Başka kullanıcının durumunu etkileyen bir yan etkiyi doğrulamadan bırakmak.
- Kodda yorum satırı.

## Çıktı

`LoginAttemptsTest` sınıfına eklenecek tek bir `block_endsAfterFifteenMinutes_andSuccessResets` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=LoginAttemptsTest#block_endsAfterFifteenMinutes_andSuccessResets` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
