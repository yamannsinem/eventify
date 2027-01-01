---
description: "F-12 · Süresi dolan ayırma koltuğu serbest bırakır, başka müşteri alabilir"
---

# TicketFlowIT · expiredHold_releasesSeat

## Rol

Sen Spring Boot Test ve MockMvc ile controller, servis, güvenlik ve veritabanını birlikte doğrulayan entegrasyon testleri yazan bir test mühendisisin.

## Görev

`TicketFlowIT` sınıfına `expiredHold_releasesSeat` adlı test metodunu yaz. Test şunu doğrular: **Süresi dolan ayırma koltuğu serbest bırakır, başka müşteri alabilir**

## Bağlam

- **F-12 · Geçici ayırma:** Seçilen koltuklar 10 dakika müşteriye ayrılır. Süre dolunca koltuk başka müşteriye açılır. Aynı koltuk iki kişiye satılamaz. Müşteri aynı etkinlikte yeniden koltuk seçerse kendi önceki ayırması bırakılır, yani kendi ayırdığı koltuğu tekrar seçebilir. Başka müşterinin ayırdığı koltuk seçilemez.
- Modül belgesi: [docs/modules/ticketing.md](../../../docs/modules/ticketing.md)
- Geliştirme prompt'u: [docs/prompts/07-ticketing.md](../../../docs/prompts/07-ticketing.md)
- Test stratejisi: [docs/07-test-strategy.md](../../../docs/07-test-strategy.md)
- Test edilen: `/events/{id}/hold, /checkout, /tickets, /organizer/sales · TicketController + SalesController`
- Test dosyası: `src/test/java/com/eventify/integration/TicketFlowIT.java`
- Sınıftaki hazırlık: H2 üzerinde organizatör Ayşe, müşteriler `musteri@eventify.local` ve `ikinci@eventify.local`, Ayşe'nin Gar Sahnesi'ndeki (5 x 10) yaklaşan 300 TL'lik "Hamlet" etkinliği vardır.

## Senaryo

- **Given** A1, birinci müşteri adına 1 dakika önce süresi dolmuş bir ayırmayla kayıtlı
- **When** ikinci müşteri A1 için ayırma gönderir
- **Then**
  - `302 /checkout/{id}` döner
  - tek `HELD` bilet ikinci müşteriye aittir

## Kurallar

- Sınıf `@SpringBootTest`, `@AutoConfigureMockMvc` ve `@ActiveProfiles("test")` ile H2 üzerinde çalışır.
- Kullanıcıyı `with(user(e-posta).roles(ROL))` ile, POST isteklerinde CSRF anahtarını `with(csrf())` ile ver.
- HTTP cevabını (durum, `redirectedUrl`, `flash()`, `model()`, içerik) doğrula; istek veri değiştiriyorsa sonucu repository ile veritabanından da doğrula.
- Test, sınıfın `@BeforeEach` ile kurduğu veriyi kullanır; veritabanı testler arasında temizlenir.
- Metoda `@DisplayName("Süresi dolan ayırma koltuğu serbest bırakır, başka müşteri alabilir")` ve `@Tag("F-12")` ekle.

## Kaçınılacaklar

- Servisi taklit etmek; entegrasyon testinde gerçek servis ve H2 kullanılır.
- CSRF anahtarını unutup yanlışlıkla `403` almak.
- Başka testlerin bıraktığı veriye güvenmek.
- Kodda yorum satırı.

## Çıktı

`TicketFlowIT` sınıfına eklenecek tek bir `expiredHold_releasesSeat` metodu ve gerekiyorsa importları. Açıklama metni yazma.

## Kabul kriterleri

- [ ] `./mvnw verify -DskipUnitTests=true '-Dit.test=TicketFlowIT#expiredHold_releasesSeat'` ile çalışır ve geçer.
- [ ] Then bölümündeki her sonuç bir assert ya da verify ile doğrulanır.
- [ ] Doğrulanan kural uygulamadan kaldırılırsa test kırmızıya döner.
- [ ] `@DisplayName` ve `@Tag` değerleri Kurallar bölümündeki gibidir.
