---
description: Adım 9 · Thymeleaf sayfaları, ortak düzen, rol bazlı menü ve paneller
---

# 09 · Arayüz sayfaları ve paneller

## Rol

Sen Thymeleaf ve sade CSS ile erişilebilir, test edilebilir sunucu taraflı sayfalar üreten bir frontend geliştiricisisin.

## Görev

Modüllerin sayfalarını ortak düzen üzerinde, rol bazlı kullanıcı menüsü, bildirim zili ve üç rolün panel sayfalarıyla birlikte tutarlı bir tasarımla yaz.

## Bağlam

- [05-ui-ux-guidelines.md](../05-ui-ux-guidelines.md): renkler, yazı tipleri, sayfa listesi, menü linkleri, etkileşim kuralları
- [modules/user-management.md](../modules/user-management.md): paneller, `PageController`, `NavigationAdvice`
- Ekran görüntüleri: [tasarim/ekranlar](../tasarim/ekranlar)

## Kurallar

- Her sayfa `th:replace="~{fragments/layout :: ...}"` ile ortak düzeni kullanır; menü ve zil bilgisi `NavigationAdvice` modelinden gelir.
- Rol bazlı görünürlük `sec:authorize="hasRole('...')"` ile yapılır; yetki kontrolü yine sunucudadır.
- Formlar `th:action` ve `th:object` kullanır; alan hataları `th:errors` ile alanın altında gösterilir, girilen değer korunur.
- Flash mesajları `flash-success`, `flash-error`, `flash-info` id'leriyle gösterilir.
- Selenium'un kullandığı her öğe sabit bir `id` taşır; listelerde id kaydın id'sini içerir (`cancel-{id}`, `status-{id}`, `remove-favorite-{id}`).
- Metinler Türkçedir; para `₺`, tarih gün ve ay adıyla gösterilir. Kullanıcı içeriği `th:text` ile basılır.
- Animasyonlar `prefers-reduced-motion` ayarında kapanır.

## Kaçınılacaklar

- Harici CDN'den yazı tipi, CSS ya da JavaScript yüklemek; her şey `static/` altındadır.
- Sayfada yalnızca renge dayalı bilgi; durum etiketleri metin de içerir ("İptal edildi", "Kapalı").
- `th:utext` ile kullanıcı verisi basmak.

## Çıktı

`templates/` altındaki bütün sayfalar, `fragments/layout.html`, `fragments/event.html`, `static/css/app.css`, `static/js/app.js`, `PageController`, `NavigationAdvice`.

## Kabul kriterleri

- [ ] `NavigationMenuIT` her rol için doğru menü linklerini doğrular.
- [ ] `PageCoverageE2E` testsiz sayfa bulmaz.
- [ ] Sayfalar mobil genişlikte taşmadan tek sütuna iner.
