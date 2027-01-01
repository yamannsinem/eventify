---
description: Ajan 1. adım · Gereksinimleri izlenebilirlik matrisiyle karşılaştırıp TESTLI / ZAYIF kararı ister
---

## Görev

Aşağıda eventify adlı Spring Boot web uygulamasının gereksinimleri ve izlenebilirlik matrisi var.
Matris, her gereksinimi doğrulayan testleri gösterir; testlerdeki @Tag etiketlerinden çıkarıldı.

## Kurallar

Testi olmayan gereksinimler ({{testiOlmayanlar}}) zaten EKSIK sayıldı, onları değerlendirme.
Diğer her gereksinim için kabul kriterlerini o gereksinimin testleriyle karşılaştır:
- Her kabul kriteri en az bir test adında açıkça karşılanıyorsa durum TESTLI olur.
- Karşılanmayan kriter varsa durum ZAYIF olur ve eksik alanına o kriteri yaz. Emin değilsen ZAYIF yaz.

## Cevap biçimi

Cevabın şu JSON biçiminde olsun:
{"gereksinimler":[{"kod":"F-01","durum":"TESTLI","eksik":"test edilmeyen kabul kriteri, yoksa boş"}],"ozet":"kapsam hakkında 2-3 cümle"}

{{gereksinimler}}
## İzlenebilirlik matrisi (gereksinim: onu doğrulayan testler)
{{matris}}
