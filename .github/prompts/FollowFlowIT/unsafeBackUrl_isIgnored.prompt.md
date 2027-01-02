---
description: "G-05 · Dış siteye yönlendiren dönüş adresleri yok sayılır"
---

# FollowFlowIT · unsafeBackUrl_isIgnored

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`FollowFlowIT` sınıfına `unsafeBackUrl_isIgnored` adlı parametreli test metodunu yaz. Test şunu doğrular: **Dış siteye yönlendiren dönüş adresleri yok sayılır**

## Bağlam

- **G-05 · Güvenlik:** Takip ve favori işlemlerinden sonra yalnızca site içi adrese yönlendirilir, dış siteye giden dönüş adresi yok sayılır. Ters eğik çizgi, boşluk ya da kontrol karakteri, kodlanmış eğik çizgi (`%2F`, `%5C`) içeren dönüş adresi de yok sayılır.
- Modül belgesi: [docs/modules/notification.md](../../../docs/modules/notification.md)
- Geliştirme prompt'u: [docs/prompts/07-notification.md](../../../docs/prompts/07-notification.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/follow/**, /favorites, /notifications, /for-you, /artists/{id} · FollowController + NotificationController + WaitlistService`
- Test dosyası: `src/test/java/com/eventify/integration/FollowFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, "Konser" ve "Tiyatro" kategorileri, "Gri Kuşlar" ve "Kent Tiyatrosu" sanatçıları, Trabzon'da "Karadeniz Arena" vardır. `createEvent(ad, kategori, sanatçı)` organizatör olarak `POST /organizer/events` gönderir, `savedEvent(...)` doğrudan kaydeder.

## Senaryo

- **Given** müşteri giriş yapmış; `back` değeri Test verisi bölümündeki dört güvensiz adresten biri (başka site, `//`, ters bölü, `javascript:`)
- **When** bu `back` değeriyle `POST /follow/artists/{id}` gönderilir
- **Then**
  - `back` yok sayılır ve `302 /artists/{id}` döner

## Test verisi

```java
@ValueSource(strings = {"//kotu.example", "https://kotu.example", "/\\kotu.example", "javascript:alert(1)",
        "/%2F%2Fkotu.example", "/%5Ckotu.example", "/\t/kotu.example"})
```

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Dış siteye yönlendiren dönüş adresleri yok sayılır")` ve `@Tag("G-05")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`FollowFlowIT` sınıfına eklenecek tek bir `unsafeBackUrl_isIgnored` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=FollowFlowIT#unsafeBackUrl_isIgnored'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
