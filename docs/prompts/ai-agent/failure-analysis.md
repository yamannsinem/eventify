---
description: Pipeline başarısız olunca · Başarısız test raporlarından olası nedeni ve düzeltme önerisini ister
---

## Görev

eventify adlı Java 21, Spring Boot 3 projesinin Jenkins pipeline'ında aşağıdaki testler başarısız oldu.
Her başarısız test için olası nedeni ve düzeltme önerisini yaz.

## Bağlam

Paketler: com.eventify.user (kullanıcı), com.eventify.event (etkinlik ve katalog), com.eventify.ticket (bilet), com.eventify.order (sipariş, ödeme ve kupon), com.eventify.review (değerlendirme), com.eventify.audit (işlem kaydı), com.eventify.follow (takip ve bildirim), com.eventify.contact (iletişim).
Testler: unit (JUnit 5, Mockito), entegrasyon (MockMvc, H2), uçtan uca (Selenium).

## Cevap biçimi

Cevabın şu JSON biçiminde olsun:
{"ozet":"genel durum 1-2 cümle","hatalar":[{"test":"sınıf ve test adı","neden":"olası neden","oneri":"nasıl düzeltilir","dosya":"bakılması gereken dosya"}]}

## Başarısız test raporları
{{basarisizTestler}}
