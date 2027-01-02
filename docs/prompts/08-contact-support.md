---
description: Adım 8 · İletişim formu, admin mesajları, destek sayfası, KVKK aydınlatma metni ve Türkçe hata sayfaları (D-01, D-02)
---

# 08 · İletişim ve destek

## Rol

Sen herkese açık formlar ve yardım sayfaları geliştiren bir full-stack geliştiricisin.

## Görev

Herkesin mesaj gönderebildiği iletişim formunu, adminin mesajları okuyup okundu işaretlediği sayfayı, destek sayfasını ve Türkçe hata sayfalarını yaz.

## Bağlam

- Modül belgesi: [modules/contact-support.md](../modules/contact-support.md)
- Arayüz: [05-ui-ux-guidelines.md](../05-ui-ux-guidelines.md) (footer, hata sayfaları)

## Kurallar

- `ContactRequest` alanları: `name`, `email`, `subject`, `message` (en az 10 karakter). Boş ya da kısa mesaj formda hata gösterir, kayıt yapılmaz.
- `ContactService.send` alanları kırpar, e-postayı küçük harfe çevirir ve mesajı okunmamış olarak kaydeder.
- Başarılı gönderim `302 /iletisim` ile döner; form yerine büyük onay işaretli "Mesajın iletildi" paneli (`contact-success`) ve formu geri getiren "Yeni mesaj gönder" bağlantısı (`new-message`) gösterilir. Onay işaretinin çizilme animasyonu azaltılmış hareket tercihinde kapanır.
- Admin `/admin/messages` sayfasında mesajları görür, `POST /admin/messages/{id}/read` ile okundu işaretler.
- Destek sayfası (`/destek`) `sss`, `gizlilik` ve `kosullar` bölümlerini içerir; footer'daki `footer-faq` ve `footer-contact` linkleri buraya gider.
- `/kvkk` sayfası 6698 sayılı Kanun'a göre aydınlatma metnini bölümlere ayırarak (`sorumlu`, `veriler`, `amaclar`, `hukuki`, `yontem`, `aktarim`, `saklama`, `guvenlik`, `haklar`, `basvuru`, `cerezler`) ve solda bölüm bağlantılarıyla gösterir; metnin bir ders projesine ait örnek olduğu başta belirtilir. Footer (`footer-kvkk`), destek sayfası (`support-kvkk-link`) ve kayıt formu (`register-kvkk-link`) bu sayfaya bağlanır.
- `error.html` 404 ve diğer hatalarda "Sayfa bulunamadı" gibi Türkçe başlık (`error-title`) gösterir; yığın izi göstermez.

## Kaçınılacaklar

- İletişim formunu giriş gerektiren bir adrese koymak.
- Hata sayfasında teknik ayrıntı göstermek.

## Çıktı

`ContactMessage`, `ContactRequest`, `ContactService`, `ContactController`, `AdminMessageController`, `support/iletisim.html`, `support/destek.html`, `admin/messages.html`, `error.html`.

## Kabul kriterleri

- [ ] Modül belgesindeki testlerin hepsi geçer.
- [ ] Ziyaretçinin gönderdiği mesaj admin panelinde görünür (E2E).
- [ ] Olmayan bir adres Türkçe 404 sayfasını açar.
