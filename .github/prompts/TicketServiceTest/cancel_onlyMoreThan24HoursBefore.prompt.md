---
description: "F-14 · Bilet etkinliğe 24 saatten fazla varken iptal edilebilir"
---

# TicketServiceTest · cancel_onlyMoreThan24HoursBefore

## Rol

Sen JUnit 5 ve Mockito ile iş kurallarını yalıtılmış olarak doğrulayan birim testleri yazan bir test mühendisisin.

## Görev

`TicketServiceTest` sınıfına `cancel_onlyMoreThan24HoursBefore` adlı parametreli test metodunu yaz. Test şunu doğrular: **Bilet etkinliğe 24 saatten fazla varken iptal edilebilir**

## Bağlam

- **F-14 · Biletlerim ve iptal:** Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/06-ticketing.md](../../../docs/prompts/06-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `com.eventify.ticket.TicketService`
- Test dosyası: `src/test/java/com/eventify/unit/TicketServiceTest.java`
- Sınıftaki hazırlık: Bilet, etkinlik ve kullanıcı depoları taklit edilir. Saat 22 Aralık 2026 12:00 olarak sabittir. 1 numaralı etkinlik 3 gün sonra, 300 TL, 5 sıra x 10 koltuklu bir salondadır. Müşteri `musteri@eventify.local`. `saveAllAndFlush` verilen biletleri geri döner.

## Senaryo

- **Given** müşterinin ödenmiş bileti, etkinliğe parametredeki kadar saat var
- **When** `cancel(7L, EMAIL)` çağrılır
- **Then**
  - izin verilen durumda bilet `CANCELLED` olur
  - izin verilmeyen durumda `TicketException` fırlatılır ve bilet `PAID` kalır

## Test verisi

```java
@CsvSource({
        "25, true",
        "24, false",
        "23, false"
})
```

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ile çalışır; bağımlılıklar `@Mock`, zaman sabit `Clock` ile verilir.
- Yalnızca senaryonun ihtiyaç duyduğu taklit davranışlarını `when(...).thenReturn(...)` ile tanımla.
- Dönen değeri `assertEquals` / `assertTrue` ile, yan etkiyi `verify` ya da `ArgumentCaptor` ile doğrula; reddedilen işlemde `verify(..., never())` kullan.
- Beklenen istisna `assertThrows` ile yakalanır; mesajı ya da alanı senaryoda geçiyorsa o da doğrulanır.
- Metoda `@DisplayName("Bilet etkinliğe 24 saatten fazla varken iptal edilebilir")` ve `@Tag("F-14")` ekle.

## Kaçınılacaklar

- Spring bağlamı açmak (`@SpringBootTest`) ya da gerçek veritabanı kullanmak.
- `LocalDateTime.now()` ile çalıştırıldığı güne bağlı beklenti yazmak.
- Senaryoda olmayan davranışları aynı testte doğrulamak.
- Kodda yorum satırı.

## Çıktı

`TicketServiceTest` sınıfına eklenecek tek bir `cancel_onlyMoreThan24HoursBefore` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw test -Dtest=TicketServiceTest#cancel_onlyMoreThan24HoursBefore` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
