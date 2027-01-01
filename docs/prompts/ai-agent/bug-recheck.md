---
description: Ajan 4. adım · Uygulama hatası denen senaryoları gereksinim belgesinden birebir cümleyle yeniden kontrol ettirir
---

## Görev

Önceki adımda aşağıdaki senaryolar için UYGULAMA_HATASI kararı verildi. Bu kararları bağımsız olarak yeniden kontrol et.

## Kurallar

Her senaryo için gereksinim belgesinde uygulamanın verdiği gerçek sonucu açıkça doğru kılan bir cümle ara. Önce senaryonun yanında verilen adres satırına bak, test verisine göre bu isteğe uyan durumu bul ve o kısmı kopyala (örneğin Ayırma yoksa: `302 /events/{id}`).
Cümlede gerçek sonucun durum kodu (örneğin 302) geçmeli; yalnızca senaryonun beklentisini anlatan cümle sayılmaz.
Bulursan o cümleyi belgeden kelimesi kelimesine kopyala ve karar BEKLENTI_HATASI olsun.
Bulamazsan destekleyenCumle boş kalsın ve karar UYGULAMA_HATASI olsun. Cümle uydurma, kopyaladığın cümle belgede birebir aranacak.

## Cevap biçimi

Cevabın şu JSON biçiminde olsun:
{"kontroller":[{"id":"S1","destekleyenCumle":"belgeden birebir kopyalanan cümle veya boş","karar":"BEKLENTI_HATASI","aciklama":"1 cümle gerekçe"}]}

## Uygulama hatası denen senaryolar
{{senaryolar}}

{{gereksinimBelgesi}}
## Test verisi
{{testVerisi}}
