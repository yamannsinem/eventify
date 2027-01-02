---
description: "F-21 · Müşteri başvurur, ikinci başvurusu engellenir, admin onaylayınca organizatör olur"
---

# OrganizerApplicationIT · customer_applies_adminApproves_customerBecomesOrganizer

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`OrganizerApplicationIT` sınıfına `customer_applies_adminApproves_customerBecomesOrganizer` adlı test metodunu yaz. Test şunu doğrular: **Müşteri başvurur, ikinci başvurusu engellenir, admin onaylayınca organizatör olur**

## Bağlam

- **F-21 · Organizatör başvurusu:** Müşteri Hesabım sayfasından organizasyon adı, telefon (05xx xxx xx xx), 81 il listesinden il, isteğe bağlı web adresi ve 30-1000 karakterlik açıklamayla organizatör olmak için başvurur. Aynı anda tek bekleyen başvurusu olabilir; organizatör ve admin başvuramaz. Admin onaylarsa kullanıcı organizatör olur ve açık oturumu kapanır. Admin reddederse en az 10 karakterlik gerekçe yazar, müşteri gerekçeyi görür ve yeniden başvurabilir. Sonuçlanmış başvuru yeniden karara bağlanamaz.
- Modül belgesi: [docs/modules/user-management.md](../../../docs/modules/user-management.md)
- Geliştirme prompt'u: [docs/prompts/04-user-management.md](../../../docs/prompts/04-user-management.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/me/organizer-application, /admin/applications · OrganizerApplicationController + AdminApplicationController`
- Test dosyası: `src/test/java/com/eventify/integration/OrganizerApplicationIT.java`
- Sınıftaki hazırlık: H2 üzerinde müşteri Deniz Kaya (`deniz@eventify.local`, `USER`) ve Demo Admin (`admin@eventify.local`, `ADMIN`) kurulur; her testten önce ve sonra başvurular ve kullanıcılar silinir. `applyAs(e-posta)` yardımcısı İzmir'den "Kıyı Organizasyon" başvurusunu CSRF anahtarıyla gönderen isteği hazırlar.

## Senaryo

- **Given** müşteri Deniz ve admin kayıtlı, başvuru yok
- **When** Deniz iki kez başvuru gönderir, başvuru sayfasını açar; admin başvurular sayfasını açıp başvuruyu onaylar
- **Then**
  - ilk başvuru `302 /me/organizer-application` döner
  - ikinci başvuru `200` ve "Değerlendirmede olan bir başvurun zaten var." mesajı döner, depoda tek başvuru kalır
  - Deniz'in sayfasında "Değerlendiriliyor" görünür, admin sayfasında "Kıyı Organizasyon" listelenir
  - onay `302 /admin/applications` döner; Deniz'in rolü `ORGANIZER`, başvuru `APPROVED` olur

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Müşteri başvurur, ikinci başvurusu engellenir, admin onaylayınca organizatör olur")` ve `@Tag("F-21")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`OrganizerApplicationIT` sınıfına eklenecek tek bir `customer_applies_adminApproves_customerBecomesOrganizer` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrganizerApplicationIT#customer_applies_adminApproves_customerBecomesOrganizer'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
