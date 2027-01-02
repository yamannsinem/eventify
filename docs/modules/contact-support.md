# Modül · İletişim ve destek

## Amaç

Herkesin iletişim formundan mesaj göndermesi, adminin mesajları okuması, sık sorulan sorular, gizlilik ve kullanım koşullarını içeren destek sayfası, KVKK aydınlatma metni ve Türkçe hata sayfaları.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| D-01 | İletişim formu | Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Gönderilince form yerine "Mesajın iletildi" onay paneli çıkar. Admin mesajları okur ve okundu olarak işaretler. |
| D-02 | KVKK aydınlatma metni | 6698 sayılı Kanun kapsamındaki aydınlatma metni (veri sorumlusu, işlenen veriler, amaçlar, hukuki sebepler, aktarım, saklama, haklar, başvuru yolu, çerezler) herkese açık `/kvkk` sayfasındadır; footer, destek sayfası ve kayıt formundan bağlantı verilir. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- İletişim formunu giriş yapmadan da herkes gönderebilir; ad, e-posta, konu ve en az 10 karakter mesaj istenir.
- Alanların baştaki ve sondaki boşlukları silinir, e-posta küçük harfe çevrilir; mesaj okunmamış olarak kaydedilir.
- Mesaj gönderilince form kaybolur, yerine büyük onay işaretli "Mesajın iletildi" paneli ve "Yeni mesaj gönder" bağlantısı çıkar.
- Admin mesajları listeler ve okundu olarak işaretler.
- `/kvkk` sayfası 6698 sayılı Kanun kapsamındaki aydınlatma metnini (veri sorumlusu, işlenen veriler, amaçlar, hukuki sebepler, aktarım, saklama, güvenlik, haklar, başvuru, çerezler) içerir; footer, destek sayfası, kayıt formu ve organizatör başvurusu bu sayfaya bağlanır.
- Destek sayfasında sık sorulan sorular, gizlilik ve kullanım koşulları bölümleri vardır; footer bu bölümlere gider.
- Olmayan adres Türkçe "Sayfa bulunamadı" sayfasını, yetkisiz adres Türkçe "Erişim engellendi" sayfasını gösterir.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `POST /iletisim` (`name`, `email`, `subject`, `message`) | Herkes | Başarılı: `302 /iletisim`. Hatalı: `200` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/applications` | Admin | `200`. Diğer roller: `403` |

## Sayfalar

`templates/support/destek.html`, `templates/support/iletisim.html`, `templates/support/kvkk.html`, `templates/admin/messages.html`, `templates/error.html`, `templates/error/403.html`

## Sınıflar

Paket: `com.eventify.contact`

| Katman | Sınıflar |
|---|---|
| Varlık ve enum | `ContactMessage` |
| Repository | `ContactMessageRepository` |
| Servis | `ContactService` |
| Controller | `AdminMessageController`, `ContactController` |
| Form ve veri nesnesi | `ContactRequest` |

## Testler

Her test adı, o testin prompt dosyasına gider.

**Birim** (3)

- [`ContactServiceTest.send_savesTrimmedUnreadMessage`](../../.github/prompts/ContactServiceTest/send_savesTrimmedUnreadMessage.prompt.md) · D-01 · Mesaj boşlukları temizlenip okunmamış olarak kaydedilir
- [`ContactServiceTest.markAsRead_setsReadTrue`](../../.github/prompts/ContactServiceTest/markAsRead_setsReadTrue.prompt.md) · D-01 · Admin mesajı okundu olarak işaretleyebilir
- [`FormValidationTest.contact_messageLengthBoundaries`](../../.github/prompts/FormValidationTest/contact_messageLengthBoundaries.prompt.md) · D-01 · İletişim formu: mesaj 10 ile 2000 karakter arasında olmalı

**Entegrasyon** (2)

- [`ContactFlowIT.admin_readsMessage`](../../.github/prompts/ContactFlowIT/admin_readsMessage.prompt.md) · D-01 · Admin gelen mesajları görür ve okundu olarak işaretler
- [`ContactFlowIT.contactForm_prefilledForMember_andShortMessageRejected`](../../.github/prompts/ContactFlowIT/contactForm_prefilledForMember_andShortMessageRejected.prompt.md) · D-01 · Giriş yapan kullanıcının adı ve e-postası forma hazır gelir, 10 karakterden kısa mesaj gönderilmez

**Uçtan uca** (3)

- [`SupportJourneyE2E.visitorMessage_appearsInAdminPanel`](../../.github/prompts/SupportJourneyE2E/visitorMessage_appearsInAdminPanel.prompt.md) · D-01 · Ziyaretçi footer'dan iletişim formuna gider, mesajı admin panelinde görünür
- [`SupportJourneyE2E.visitor_opensSupportPageFromFooter`](../../.github/prompts/SupportJourneyE2E/visitor_opensSupportPageFromFooter.prompt.md) · D-02 · Ziyaretçi footer'dan destek sayfasına, oradan KVKK aydınlatma metnine gider
- [`SupportJourneyE2E.unknownPage_showsNotFoundPage`](../../.github/prompts/SupportJourneyE2E/unknownPage_showsNotFoundPage.prompt.md) · — · Giriş yapmış kullanıcı olmayan bir adres açınca Türkçe 404 sayfası görür

## İlgili prompt

[prompts/08-contact-support.md](../prompts/08-contact-support.md)
