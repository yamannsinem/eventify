# Modül · İletişim ve destek

## Amaç

Herkesin iletişim formundan mesaj göndermesi, adminin mesajları okuması, sık sorulan sorular, gizlilik ve kullanım koşullarını içeren destek sayfası ve Türkçe hata sayfaları.

## Gereksinimler

| Kod | Gereksinim | Kabul kriterleri |
|---|---|---|
| D-01 | İletişim formu | Herkes mesaj gönderebilir, mesaj en az 10 karakterdir. Admin mesajları okur ve okundu olarak işaretler. |

Kaynak: [02-functional-requirements.md](../02-functional-requirements.md)

## İş kuralları

- İletişim formunu giriş yapmadan da herkes gönderebilir; ad, e-posta, konu ve en az 10 karakter mesaj istenir.
- Alanların baştaki ve sondaki boşlukları silinir, e-posta küçük harfe çevrilir; mesaj okunmamış olarak kaydedilir.
- Admin mesajları listeler ve okundu olarak işaretler.
- Destek sayfasında sık sorulan sorular, gizlilik ve kullanım koşulları bölümleri vardır; footer bu bölümlere gider.
- Olmayan adres Türkçe "Sayfa bulunamadı" sayfasını, yetkisiz adres Türkçe "Erişim engellendi" sayfasını gösterir.

## Adresler

| Metot ve adres | Kim | Beklenen |
|---|---|---|
| `POST /iletisim` (`name`, `email`, `subject`, `message`) | Herkes | Başarılı: `302 /iletisim`. Hatalı: `200` |
| `GET /admin`, `/admin/users`, `/admin/categories`, `/admin/events`, `/admin/messages`, `/admin/sales`, `/admin/coupons`, `/admin/logs` | Admin | `200`. Diğer roller: `403` |

## Sayfalar

`templates/support/destek.html`, `templates/support/iletisim.html`, `templates/admin/messages.html`, `templates/error.html`, `templates/error/403.html`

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

**Birim** (2)

- [`ContactServiceTest.send_savesTrimmedUnreadMessage`](../../.github/prompts/ContactServiceTest/send_savesTrimmedUnreadMessage.prompt.md) · D-01 · Mesaj boşlukları temizlenip okunmamış olarak kaydedilir
- [`ContactServiceTest.markAsRead_setsReadTrue`](../../.github/prompts/ContactServiceTest/markAsRead_setsReadTrue.prompt.md) · D-01 · Admin mesajı okundu olarak işaretleyebilir

**Entegrasyon** (3)

- [`ContactFlowIT.visitor_sendsMessage`](../../.github/prompts/ContactFlowIT/visitor_sendsMessage.prompt.md) · D-01 · Giriş yapmamış ziyaretçi mesaj gönderebilir, mesaj veritabanına kaydedilir
- [`ContactFlowIT.emptyMessage_showsError`](../../.github/prompts/ContactFlowIT/emptyMessage_showsError.prompt.md) · D-01 · Boş mesaj gönderilemez, formda hata gösterilir
- [`ContactFlowIT.admin_readsMessage`](../../.github/prompts/ContactFlowIT/admin_readsMessage.prompt.md) · D-01 · Admin gelen mesajları görür ve okundu olarak işaretler

**Uçtan uca** (3)

- [`SupportJourneyE2E.visitorMessage_appearsInAdminPanel`](../../.github/prompts/SupportJourneyE2E/visitorMessage_appearsInAdminPanel.prompt.md) · D-01 · Ziyaretçi footer'dan iletişim formuna gider, mesajı admin panelinde görünür
- [`SupportJourneyE2E.visitor_opensSupportPageFromFooter`](../../.github/prompts/SupportJourneyE2E/visitor_opensSupportPageFromFooter.prompt.md) · — · Ziyaretçi footer'dan sık sorulan sorulara gider, destek sayfası bölümleriyle açılır
- [`SupportJourneyE2E.unknownPage_showsNotFoundPage`](../../.github/prompts/SupportJourneyE2E/unknownPage_showsNotFoundPage.prompt.md) · — · Giriş yapmış kullanıcı olmayan bir adres açınca Türkçe 404 sayfası görür

## İlgili prompt

[prompts/12-contact-support.md](../prompts/12-contact-support.md)
