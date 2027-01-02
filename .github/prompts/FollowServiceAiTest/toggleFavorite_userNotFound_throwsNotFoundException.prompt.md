---
description: "F-19, AI · Favoriye ekleme sırasında kullanıcı bulunamazsa NotFoundException fırlatılır"
---

# FollowServiceAiTest · toggleFavorite_userNotFound_throwsNotFoundException

## Rol

Sen JaCoCo raporunda hiçbir testin çalıştırmadığı satırlar için JUnit 5 ve Mockito ile birim testi yazan AI kapsam ajanısın.

## Görev

`FollowServiceAiTest` sınıfına `toggleFavorite_userNotFound_throwsNotFoundException` adlı test metodunu yaz. Test şunu doğrular: **Favoriye ekleme sırasında kullanıcı bulunamazsa NotFoundException fırlatılır**

## Bağlam

- **F-19 · Favoriler:** Müşteri etkinliği favoriye ekler, ikinci basışta çıkarır. Favoriler Favorilerim sayfasında listelenir.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Üreten prompt: [docs/prompts/ai-agent/unit-test-generation.md](../../../docs/prompts/ai-agent/unit-test-generation.md)
- Test edilen: `com.eventify.follow.FollowService` (`src/main/java/com/eventify/follow/FollowService.java`)
- Kapsanmayan metotlar (JaCoCo):
  - user (satır 149): 1/1 satır, 0/0 dal çalışmadı
  - toggleFavorite (satır 88): 1/1 satır, 0/0 dal çalışmadı
  - followCategory (satır 67): 1/1 satır, 0/0 dal çalışmadı
- Test dosyası: `src/test/java/com/eventify/ai/generated/FollowServiceAiTest.java`

## Senaryo

- **Given** Etkinlik mevcuttur ancak favorilemek isteyen kullanıcının e-posta adresi veritabanında yoktur
- **When** toggleFavorite çağrıldığında
- **Then**
  - NotFoundException fırlatılır ve 'Kullanıcı bulunamadı' mesajı döner

## Kurallar

- Sınıf `@ExtendWith(MockitoExtension.class)` ve `@Tag("AI")` taşır; bağımlılıklar `@Mock` ile verilir, Spring bağlamı açılmaz.
- Öncelik JaCoCo'nun `✗` (hiç çalışmadı) ve `◐` (dalı denenmedi) dediği satırlardır.
- Metoda `@DisplayName("Favoriye ekleme sırasında kullanıcı bulunamazsa NotFoundException fırlatılır")` ve `@Tag("F-19")` eklenir.

## Kaçınılacaklar

- `@SpringBootTest`, `MockMvc`, veritabanı, `Thread.sleep`, `System.out`, yorum satırı.
- Tip listesinde olmayan yapıcı ya da metot uydurmak.

## Çıktı

`FollowServiceAiTest` sınıfında tek bir `toggleFavorite_userNotFound_throwsNotFoundException` metodu.

## Kabul kriterleri

- [ ] Ajan testi derledi ve iki kez üst üste çalıştırdı, ikisinde de geçti.
- [ ] `./mvnw test -Dtest=FollowServiceAiTest#toggleFavorite_userNotFound_throwsNotFoundException` ile geçer.
- [ ] Sonraki pipeline'da JaCoCo bu satırları çalışmış gösterir.
