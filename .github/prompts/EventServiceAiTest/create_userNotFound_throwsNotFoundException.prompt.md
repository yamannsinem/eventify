---
description: "F-08, AI · Etkinlik oluşturulurken organizatör e-postası bulunamazsa NotFoundException fırlatılır"
---

# EventServiceAiTest · create_userNotFound_throwsNotFoundException

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`EventServiceAiTest` sınıfına `create_userNotFound_throwsNotFoundException` adlı test metodunu yaz. Test şunu doğrular: **Etkinlik oluşturulurken organizatör e-postası bulunamazsa NotFoundException fırlatılır**

## Bağlam

- **F-08 · Etkinlik yönetimi:** Organizatör etkinlik oluşturur, düzenler ve siler. Yalnızca kendi etkinliğini yönetebilir. Tarih ileri bir tarih olmalı, fiyat 0-100000 TL arasında olmalıdır. İsteğe bağlı olarak ön sıralar (1. kategori) ve orta sıralar (2. kategori) için ayrı fiyat girilebilir. Bileti satılmış etkinlik silinemez.
- Modül belgesi: [docs/modules/event-catalog.md](../../../docs/modules/event-catalog.md)
- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)
- Test edilen: `com.eventify.event.EventService` (`src/main/java/com/eventify/event/EventService.java`)
- Kapsanmayan metotlar (JaCoCo):
  - findVenue (satır 225): 1/1 satır, 0/0 dal çalışmadı
  - findArtist (satır 220): 1/1 satır, 0/0 dal çalışmadı
  - findCategory (satır 215): 1/1 satır, 0/0 dal çalışmadı
  - create (satır 107): 1/1 satır, 0/0 dal çalışmadı
- Test dosyası: `src/test/java/com/eventify/ai/generated/EventServiceAiTest.java`

## Senaryo

- **Given** userRepository verilen e-posta için boş Optional döner
- **When** eventService.create çağrıldığında
- **Then**
  - NotFoundException fırlatılır ve hata mesajı 'Kullanıcı bulunamadı' olur

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Etkinlik oluşturulurken organizatör e-postası bulunamazsa NotFoundException fırlatılır")` ve `@Tag("F-08")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`EventServiceAiTest` sınıfında tek bir `create_userNotFound_throwsNotFoundException` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=EventServiceAiTest#create_userNotFound_throwsNotFoundException` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
