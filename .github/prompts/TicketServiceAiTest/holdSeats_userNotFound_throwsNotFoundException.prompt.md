---
description: "F-12, AI · Var olmayan kullanıcı için koltuk ayrılmaya çalışıldığında NotFoundException fırlatılır"
---

# TicketServiceAiTest · holdSeats_userNotFound_throwsNotFoundException

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`TicketServiceAiTest` sınıfına `holdSeats_userNotFound_throwsNotFoundException` adlı test metodunu yaz. Test şunu doğrular: **Var olmayan kullanıcı için koltuk ayrılmaya çalışıldığında NotFoundException fırlatılır**

## Bağlam

- **F-12 · Geçici ayırma:** Seçilen koltuklar 10 dakika müşteriye ayrılır. Süre dolunca koltuk başka müşteriye açılır. Aynı koltuk iki kişiye satılamaz. Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır, yani kendi ayırdığı koltuğu tekrar seçebilir. Başka müşterinin ayırdığı koltuk seçilemez.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)
- Test edilen: `com.eventify.ticket.TicketService` (`src/main/java/com/eventify/ticket/TicketService.java`)
- Kapsanmayan metotlar (JaCoCo):
  - cancel (satır 127): 1/1 satır, 0/0 dal çalışmadı
  - holdSeats (satır 69): 2/2 satır, 0/0 dal çalışmadı
- Test dosyası: `src/test/java/com/eventify/ai/generated/TicketServiceAiTest.java`

## Senaryo

- **Given** Etkinlik mevcut ancak userRepository e-posta için boş Optional dönmektedir
- **When** holdSeats metodu çağrıldığında
- **Then**
  - NotFoundException fırlatılır
  - Hata mesajı 'Kullanıcı bulunamadı' olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Var olmayan kullanıcı için koltuk ayrılmaya çalışıldığında NotFoundException fırlatılır")` ve `@Tag("F-12")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`TicketServiceAiTest` sınıfında tek bir `holdSeats_userNotFound_throwsNotFoundException` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=TicketServiceAiTest#holdSeats_userNotFound_throwsNotFoundException` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
