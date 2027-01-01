---
description: "G-06 · Beşinci hatalı denemeden sonra e-posta engellenir, büyük küçük harf ve boşluk fark etmez"
---

# LoginAttemptsTest · fifthFailure_blocksEmail

## Rol

Sen güvenlik bileşenlerini taklit nesne kullanmadan, gerçek nesnelerle birim seviyesinde test eden bir test mühendisisin.

## Görev

`LoginAttemptsTest` sınıfına `fifthFailure_blocksEmail` adlı test metodunu yaz. Test şunu doğrular: **Beşinci hatalı denemeden sonra e-posta engellenir, büyük küçük harf ve boşluk fark etmez**

## Bağlam

- **G-06 · Güvenlik:** Aynı e-postayla üst üste 5 hatalı giriş yapılırsa o e-postayla 15 dakika giriş yapılamaz (`302 /login?blocked`), doğru şifre de kabul edilmez. Başarılı giriş hatalı deneme sayısını sıfırlar.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/03-authentication.md](../../../docs/prompts/03-authentication.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.user.LoginAttempts`
- Test dosyası: `src/test/java/com/eventify/unit/LoginAttemptsTest.java`
- Sınıftaki hazırlık: Taklit nesne yoktur. Saat, testte elle ileri alınabilen bir `Clock` ile 22 Aralık 2026 12:00 (İstanbul) olarak başlar. E-posta `ayse@mail.com`.

## Senaryo

- **Given** `ayse@mail.com` için hiç hatalı deneme yok
- **When** 4 hatalı deneme kaydedilir, sonra 5. deneme ` AYSE@mail.com ` yazılışıyla kaydedilir
- **Then**
  - 4. denemeden sonra e-posta engelli değildir
  - 5. denemeden sonra e-posta engellidir (büyük küçük harf ve boşluk fark etmez)
  - başka bir e-posta engellenmez

## Kurallar

- Taklit nesne kullanılmaz; sınıf gerçek nesnelerle kurulur (zaman için elle ilerletilen bir `Clock`, oturumlar için gerçek `SessionRegistryImpl`).
- Spring bağlamı açılmaz; test yalnızca sınıfın kendi kuralını doğrular.
- Sınır değerler (4. ve 5. deneme, 14. ve 15. dakika) ayrı ayrı doğrulanır.
- Metoda `@DisplayName("Beşinci hatalı denemeden sonra e-posta engellenir, büyük küçük harf ve boşluk fark etmez")` ve `@Tag("G-06")` ekle.

## Kaçınılacaklar

- `Thread.sleep` ile gerçekten beklemek; zaman `Clock` ile ileri alınır.
- Spring bağlamı açmak ya da veritabanı kullanmak.
- Başka kullanıcının durumunu etkileyen bir yan etkiyi doğrulamadan bırakmak.
- Kodda yorum satırı.

## Çıktı

`LoginAttemptsTest` sınıfına eklenecek tek bir `fifthFailure_blocksEmail` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=LoginAttemptsTest#fifthFailure_blocksEmail` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
