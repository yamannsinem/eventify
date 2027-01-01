---
description: Ajan 3. adım · Beklenenden farklı sonuçlanan senaryolar için uygulama hatası mı, beklenti hatası mı kararı ister
---

## Görev

Aşağıdaki senaryolarda beklenen sonuç ile uygulamanın verdiği gerçek cevap farklı çıktı. Her senaryo test verisinin ilk hali üzerinde ayrı çalıştırıldı.
Her senaryonun yanında isteğin adres tablosundaki satırı verildi. O satırdaki beklenen sonuç genel kurallardan önce gelir. Satırdaki durumlardan hangisinin bu isteğe uyduğunu test verisine bakarak seç. Gerçek sonuç o duruma uyuyorsa karar BEKLENTI_HATASI olur.
UYGULAMA_HATASI: uygulama gereksinime aykırı davranıyor.
BEKLENTI_HATASI: senaryodaki beklenti yanlış, uygulamanın davranışı gereksinime uygun.

## Kurallar

Karar vermeden önce her senaryo için şu kanıtları yaz: isteği hangi rol gönderdi, istekteki kayıt (koltuk, bilet, etkinlik, bildirim, yorum, kupon) test verisinde kime ait, adres tablosundaki satır bu istek için ne bekliyor.
UYGULAMA_HATASI kararını yalnızca gerçek sonuç bu satıra veya test verisine açıkça aykırıysa ver.

## Cevap biçimi

Cevabın şu JSON biçiminde olsun:
{"degerlendirmeler":[{"id":"S1","istegiYapan":"MUSTERI2","kayitSahibi":"A2 koltuğu MUSTERI2 adına ayrılmış","adresSatiri":"POST /events/{id}/hold: başarılı 302 /checkout/{id}","karar":"BEKLENTI_HATASI","aciklama":"1-2 cümle gerekçe"}]}

## Farklı çıkan senaryolar
{{senaryolar}}

{{adresler}}
## Test verisi
{{testVerisi}}
