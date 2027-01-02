---
description: "F-14, AI · Var olmayan bilet iptal edilmeye çalışıldığında NotFoundException fırlatılır"
---

# TicketServiceAiTest · cancel_ticketNotFound_throwsNotFoundException

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`TicketServiceAiTest` sınıfına `cancel_ticketNotFound_throwsNotFoundException` adlı test metodunu yaz. Test şunu doğrular: **Var olmayan bilet iptal edilmeye çalışıldığında NotFoundException fırlatılır**

## Bağlam

- **F-14 · Biletlerim ve iptal:** Müşteri yalnızca kendi biletlerini görür ve iptal eder. Etkinliğe 24 saatten fazla varsa iptal edilebilir, iptal edilen koltuk yeniden satışa açılır.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)
- Test edilen: `com.eventify.ticket.TicketService` (`src/main/java/com/eventify/ticket/TicketService.java`)
- Kapsanmayan metotlar (JaCoCo):
  - cancel (satır 127): 1/1 satır, 0/0 dal çalışmadı
  - holdSeats (satır 69): 2/2 satır, 0/0 dal çalışmadı
- Test dosyası: `src/test/java/com/eventify/ai/generated/TicketServiceAiTest.java`

## Senaryo

- **Given** ticketRepository verilen bilet id için boş Optional dönmektedir
- **When** cancel metodu çağrıldığında
- **Then**
  - NotFoundException fırlatılır
  - Hata mesajı 'Bilet bulunamadı' olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Var olmayan bilet iptal edilmeye çalışıldığında NotFoundException fırlatılır")` ve `@Tag("F-14")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`TicketServiceAiTest` sınıfında tek bir `cancel_ticketNotFound_throwsNotFoundException` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=TicketServiceAiTest#cancel_ticketNotFound_throwsNotFoundException` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
