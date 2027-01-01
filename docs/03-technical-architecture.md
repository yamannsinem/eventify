# 03 · Teknik mimari

## Teknolojiler

| Alan | Seçim |
|---|---|
| Dil ve çatı | Java 21, Spring Boot 3.5, Maven Wrapper |
| Web | Spring MVC, Thymeleaf, `thymeleaf-extras-springsecurity6` |
| Güvenlik | Spring Security (form girişi, BCrypt, CSRF) |
| Veri | Spring Data JPA, Hibernate, PostgreSQL; testlerde H2 (`MODE=PostgreSQL`) |
| Doğrulama | Jakarta Validation |
| Test | JUnit 5, Mockito, MockMvc, Selenium (headless Chrome), JaCoCo |
| CI/CD | Jenkins (Windows, yerel), GitHub webhook, ngrok |
| AI ajanı | OpenAI uyumlu bir LLM API'si, Jackson, `java.net.http.HttpClient` |

## Paket yapısı

Kod özelliğe göre paketlenir. Her paket kendi varlığını, deposunu, servisini, controller'ını, formlarını ve istisnalarını taşır.

```text
src/main/java/com/eventify/
├── user/      User, Role, UserRepository, UserService, AccountService, AdminUserService,
│              CustomUserDetailsService, AuthController, AccountController, AdminUserController
├── event/     Event, Category, Artist, Venue, EventService, CatalogService, EventController,
│              EventApiController, OrganizerEventController, OrganizerCatalogController, Admin*Controller
├── ticket/    Ticket, TicketStatus, TicketService, TicketController, SalesController, SalesRow
├── order/     TicketOrder, Payment, Coupon, OrderService, CouponService, OrderController, AdminCouponController
├── review/    Review, ReviewService, ReviewController
├── follow/    ArtistFollow, CategoryFollow, Favorite, Notification, FollowService, NotificationService, *Controller
├── audit/     AuditLog, AuditAction, AuditService, AdminAuditController
├── contact/   ContactMessage, ContactService, ContactController, AdminMessageController
├── common/web NavigationAdvice (menü, zil, rol bilgisi), PageController (destek sayfası)
└── config/    SecurityConfig, PasswordConfig, TimeConfig, LocaleConfig, DataInitializer, Demo*Initializer
```

## Katmanlar

```mermaid
flowchart TB
    B["Tarayıcı / REST istemcisi"] --> C["Controller<br/>adres, form doğrulama, yönlendirme, flash mesajı"]
    C --> S["Service<br/>iş kuralı, sahiplik kontrolü, işlem kaydı, @Transactional"]
    S --> R["Repository<br/>Spring Data JPA sorguları"]
    R --> E["Entity<br/>JPA varlığı ↔ tablo"]
    C --> V["Thymeleaf sayfası<br/>templates/&lt;modül&gt;/*.html"]
    C --> J["JSON<br/>EventResponse"]
```

| Katman | Sorumluluk | Örnek |
|---|---|---|
| Entity | Tablo alanları, ilişkiler, küçük durum değişiklikleri (`markPaid`, `use`, `refund`) | `Ticket`, `Coupon` |
| Repository | Sorgu metotları, gerektiğinde `@EntityGraph` | `TicketRepository.findByEventIdAndStatusIn` |
| Service | İş kuralları, sınır değerler, yetki ve sahiplik, işlem kaydı | `OrderService.checkout` |
| Controller | Adres eşleme, `@Valid` form, hata mesajını sayfaya taşıma, yönlendirme | `TicketController` |
| View | Thymeleaf sayfaları ve ortak parçalar (`fragments/layout.html`, `fragments/event.html`) | `tickets/checkout.html` |

## Önemli tasarım kararları

- **Zaman:** Bütün servisler zamanı `Clock` bean'inden alır (`config/TimeConfig`). Birim testleri sabit bir saat verir, 10 dakikalık ayırma ve 24 saatlik iptal sınırı bu sayede sınır değerleriyle test edilir.
- **Açık oturumda tembel yükleme yok:** `spring.jpa.open-in-view: false`. Sayfanın ihtiyaç duyduğu ilişkiler sorguda yüklenir.
- **Zincirleme silme:** Kullanıcıya ve etkinliğe bağlı satırlar `@OnDelete(action = CASCADE)` ile veritabanında silinir.
- **Koltuk kilidi:** `tickets.seat_lock` sütunu (`etkinlikId-koltuk`) tekildir; aynı koltuğa iki aktif bilet veritabanı düzeyinde de engellenir.
- **Modül istisnaları:** Her modül Türkçe mesaj taşıyan kendi istisnalarını fırlatır (`TicketException`, `CouponException`, `ReviewException` …), controller bunları flash mesajına çevirir.
- **Demo veri:** `DataInitializer` ve `Demo*Initializer` sınıfları demo kullanıcıları ve örnek verileri yalnızca eksikse ekler; şifreler `.env` dosyasından okunur.

## Ortamlar

| Ortam | Veritabanı | Ayar |
|---|---|---|
| Geliştirme | PostgreSQL | `application.yml` + `.env` (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) |
| Test | H2 bellek içi | `application-test.yml`, `@ActiveProfiles("test")` |
| Deploy | PostgreSQL | Jenkins'in kopyaladığı jar, `C:/eventify-deploy`, port 8090 |

## İlgili belgeler ve prompt'lar

- [04-database-design.md](04-database-design.md), [06-authentication-authorization.md](06-authentication-authorization.md)
- [prompts/01-project-setup.md](prompts/01-project-setup.md)
