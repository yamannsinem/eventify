---
description: "F-21 · Eksik başvuru formu hatalarıyla geri döner, sonuçlanmış başvuru ikinci kez onaylanamaz"
---

# OrganizerApplicationIT · invalidForm_andDecidedApplicationCannotBeApprovedAgain

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`OrganizerApplicationIT` sınıfına `invalidForm_andDecidedApplicationCannotBeApprovedAgain` adlı test metodunu yaz. Test şunu doğrular: **Eksik başvuru formu hatalarıyla geri döner, sonuçlanmış başvuru ikinci kez onaylanamaz**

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
- **When** Deniz boş organizasyon adı, sabit hat telefonu, ftp:// web adresi ve kısa açıklamayla başvurur; sonra geçerli başvuru yapar, admin onaylar ve bir kez daha onaylamaya çalışır; en son olmayan başvuruyu onaylamaya çalışır
- **Then**
  - hatalı formda `200` ve dört alanın hata mesajı görünür, başvuru kaydedilmez
  - ikinci onayda "Bu başvuru zaten sonuçlandırılmış." hatası gelir
  - olmayan başvuruda "Başvuru bulunamadı." hatası gelir

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Eksik başvuru formu hatalarıyla geri döner, sonuçlanmış başvuru ikinci kez onaylanamaz")` ve `@Tag("F-21")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`OrganizerApplicationIT` sınıfına eklenecek tek bir `invalidForm_andDecidedApplicationCannotBeApprovedAgain` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=OrganizerApplicationIT#invalidForm_andDecidedApplicationCannotBeApprovedAgain'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
