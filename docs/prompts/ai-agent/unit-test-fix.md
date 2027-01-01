---
description: Kapsam ajanı · Derlenmeyen ya da başarısız olan AI birim testini hata çıktısıyla düzelttirir
---

## Görev

Önceki adımda `{{hedefSinif}}` için yazdığın `{{testSinifi}}` sınıfı kabul edilmedi. Aşağıdaki hataları düzelt ve sınıfın tamamını yeniden yaz.

## Kurallar

- Derleme hatasında yalnızca tip listesinde yazan yapıcıları ve metotları kullan, eksik importları ekle.
- Başarısız testte önce kapsanmayan koda bakarak hangi tarafın yanlış olduğuna karar ver: test, sınıfın gerçek davranışını beklemeli. Sınıfın davranışına uymayan beklentiyi düzelt ya da o testi çıkar.
- İlk cevaptaki kurallar aynen geçerli: paket `com.eventify.ai.generated`, sınıf adı `{{testSinifi}}`, `@Tag("AI")`, Türkçe `@DisplayName`, Spring bağlamı yok, yorum satırı yok.
- `testler` listesini kodda kalan test metotlarına göre güncelle.

## Cevap biçimi

Cevabın ilk adımdaki JSON biçiminde olsun:
{"kod":"package com.eventify.ai.generated; ...","testler":[{"metot":"...","gereksinim":"F-xx ya da boş","displayName":"...","given":"...","when":"...","then":["..."]}]}

## Hatalar

{{hatalar}}

## Kabul edilmeyen kod

```java
{{kod}}
```

## Kapsanmayan kod: {{kaynakYolu}}

```java
{{eksikKod}}
```

## Kullanılabilecek tipler

```text
{{tipler}}
```
