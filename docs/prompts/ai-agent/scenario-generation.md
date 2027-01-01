---
description: Ajan 2. adım · Çalışan uygulamaya gönderilecek HTTP test senaryolarını ürettirir
---

## Görev

eventify uygulaması şu anda çalışıyor. Aşağıdaki gereksinimler, adres tablosu ve test verisine göre uygulamaya HTTP isteğiyle gönderilecek {{senaryoSayisi}} test senaryosu üret.

Öncelik ver: önceki analizde eksik veya zayıf bulunan gereksinimler ({{oncelikliGereksinimler}}), rol yetkileri, iş kuralı sınır değerleri, geçersiz girdiler, başkasının kaydına erişim ve CSRF koruması.

## Kurallar

- Yalnızca adres tablosundaki adresleri ve test verisindeki id'leri kullan.
- Her senaryo test verisinin aşağıdaki ilk hali üzerinde ayrı çalıştırılır, senaryolar birbirini etkilemez.
- beklenenDurum ve beklenenYonlendirme değerlerini adres tablosunda o isteğin satırından al. Satırda yazmayan durumlarda genel kuralları uygula.
- rol değerleri: ZIYARETCI, MUSTERI, MUSTERI2, ORGANIZATOR, ORGANIZATOR2, ADMIN. Ajan isteği göndermeden önce bu rolle giriş yapar.
- Her senaryo tek bir HTTP isteğidir. metod GET veya POST olur. form alanındaki her değer bir dizidir, örneğin {"seats":["A3","A4"]}.
- csrf false ise istek CSRF anahtarı olmadan gönderilir.
- beklenenDurum 200, 302, 400, 403 veya 404 olur. 302 bekliyorsan beklenenYonlendirme alanına yönlendirilen yolu yaz, örneğin "/tickets". Değilse null yaz.
- Kullanıcı kilitleme ve rol değiştirme senaryolarında yalnızca YEDEK kullanıcıyı, silme senaryolarında yalnızca "Silinecek Etkinlik" ve "Boş Kategori" kayıtlarını hedef al.
- Yetki, güvenlik ve parayla ilgili senaryolarda kritik true olsun.

## Cevap biçimi

Cevabın şu JSON biçiminde olsun:
{"senaryolar":[{"id":"S1","baslik":"kısa başlık","gereksinim":"F-11","rol":"ORGANIZATOR","metod":"POST","yol":"/events/1/hold","form":{"seats":["A3"]},"csrf":true,"beklenenDurum":403,"beklenenYonlendirme":null,"kritik":true,"gerekce":"neden bu sonucu bekliyorsun"}]}

{{gereksinimBelgesi}}
## Test verisi
{{testVerisi}}
