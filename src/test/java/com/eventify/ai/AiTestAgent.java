package com.eventify.ai;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
import com.eventify.follow.ArtistFollow;
import com.eventify.follow.ArtistFollowRepository;
import com.eventify.follow.CategoryFollow;
import com.eventify.follow.CategoryFollowRepository;
import com.eventify.follow.Notification;
import com.eventify.follow.NotificationRepository;
import com.eventify.order.Coupon;
import com.eventify.order.CouponRepository;
import com.eventify.review.Review;
import com.eventify.review.ReviewRepository;
import com.eventify.ticket.Ticket;
import com.eventify.ticket.TicketRepository;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assumptions.abort;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("AI test ajanı")
class AiTestAgent {

    private static final String PASSWORD = "Ajan.Test123";
    private static final int MAX_SCENARIOS = 12;
    private static final int MIN_SCENARIOS = 4;
    private static final int TOKENS_PER_SCENARIO = 130;
    private static final Path OUTPUT = Path.of("target", "ai-agent");
    private static final Path SNAPSHOT = Path.of("target", "ai-ajan-baslangic-verisi.sql");
    private static final Pattern PAGE_TEXT = Pattern.compile(
            "<title>([^<]*)</title>|class=\"(?:alert[^\"]*|field-error)\"[^>]*>([^<]+)<");

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ArtistFollowRepository artistFollowRepository;

    @Autowired
    private CategoryFollowRepository categoryFollowRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final Map<String, String> accounts = new LinkedHashMap<>();

    @TestFactory
    @DisplayName("LLM senaryosu")
    Stream<DynamicTest> scenariosFromLlm() throws Exception {
        AgentConfig config = AgentConfig.load();
        if (Boolean.getBoolean("ai.required")) {
            assertTrue(config.hasApiKey(), "LLM_API_KEY tanımlı değil, AI ajanı çalıştırılamadı");
        }
        assumeTrue(config.hasApiKey(), "LLM_API_KEY tanımlı olmadığı için AI ajanı atlandı");

        long start = System.currentTimeMillis();
        LlmLog log = new LlmLog();
        LlmClient llm = new LlmClient(config, log);
        String requirements = Files.readString(Path.of("docs", "gereksinimler.md"), StandardCharsets.UTF_8);
        String testData = seedTestData();
        saveSnapshot();

        try {
            TraceabilityMatrix matrix = TraceabilityMatrix.build(requirements, Path.of("src", "test", "java"));
            JsonNode coverage = mergeCoverage(matrix,
                    llm.askJson("1. Gereksinim kapsam analizi", coveragePrompt(requirements, matrix)));
            String gaps = gaps(coverage);
            int scenarioCount = scenarioCount(llm.answerBudget(scenarioPrompt(requirements, testData, gaps, MAX_SCENARIOS)));
            JsonNode generated = llm.askJson("2. Test senaryosu üretimi", scenarioPrompt(requirements, testData, gaps, scenarioCount));

            List<ScenarioRun> runs = new ArrayList<>();
            for (JsonNode node : generated.path("senaryolar")) {
                restoreSnapshot();
                runs.add(run(Scenario.from(node)));
            }
            assertFalse(runs.isEmpty(), "LLM hiç senaryo üretmedi");

            AddressTable addressTable = AddressTable.parse(requirements);
            List<ScenarioRun> mismatched = runs.stream().filter(run -> !run.matched()).toList();
            if (!mismatched.isEmpty()) {
                JsonNode review = llm.askJson("3. Farklı çıkan sonuçların değerlendirmesi",
                        reviewPrompt(requirements.substring(requirements.indexOf("## Adresler")), testData, mismatched, addressTable), "medium");
                runs = applyVerdicts(runs, review);
            }

            List<ScenarioRun> claimedBugs = runs.stream().filter(ScenarioRun::appBug).toList();
            if (!claimedBugs.isEmpty()) {
                JsonNode recheck = llm.askJson("4. Uygulama hatası kararlarının ikinci kontrolü",
                        recheckPrompt(requirements, testData, claimedBugs, addressTable), "medium");
                runs = applyRecheck(runs, recheck, requirements);
            }

            long seconds = (System.currentTimeMillis() - start) / 1000;
            AgentReport.write(OUTPUT.resolve("ai-test-raporu.md"), config.model(), coverage, runs, log.size(), seconds);

            Stream<DynamicTest> coverageTests = matrix.requirements().stream().map(code -> DynamicTest.dynamicTest(
                    "Kapsam " + code, () -> checkCoverage(matrix, code)));
            Stream<DynamicTest> scenarioTests = runs.stream().map(run -> DynamicTest.dynamicTest(
                    run.scenario().id() + " " + run.scenario().title(), () -> check(run)));
            return Stream.concat(coverageTests, scenarioTests);
        } finally {
            log.write(OUTPUT.resolve("llm-kayitlari.md"), config.model());
        }
    }

    private void checkCoverage(TraceabilityMatrix matrix, String code) {
        if (matrix.testsOf(code).isEmpty()) {
            abort(code + " gereksinimini doğrulayan test yok, test eklenmeli.");
        }
    }

    private void check(ScenarioRun run) {
        if (run.matched()) {
            return;
        }
        String detail = "beklenen " + run.scenario().expected() + ", gerçek " + run.actual() + ". " + run.explanation();
        if (!run.appBug()) {
            abort("LLM'in beklentisi hatalıydı: " + detail);
        }
        if (!run.scenario().critical()) {
            abort("Kritik olmayan uygulama hatası: " + detail);
        }
        fail("Uygulama hatası: " + detail);
    }

    private ScenarioRun run(Scenario scenario) throws IOException, InterruptedException {
        AppClient client = new AppClient("http://localhost:" + port);
        if (!scenario.role().equals("ZIYARETCI")) {
            String email = accounts.get(scenario.role());
            if (email == null || !client.login(email, PASSWORD)) {
                return new ScenarioRun(scenario, 0, "", "", "BEKLENTI_HATASI",
                        scenario.role() + " rolüyle giriş yapılamadı, senaryo çalıştırılmadı.");
            }
        }
        AppClient.Response response = scenario.method().equals("POST")
                ? client.post(scenario.path(), scenario.form(), scenario.csrf())
                : client.get(scenario.path() + query(scenario.form()));
        return new ScenarioRun(scenario, response.status(), response.location(), pageText(response.body()), "", "");
    }

    private List<ScenarioRun> applyVerdicts(List<ScenarioRun> runs, JsonNode review) {
        Map<String, JsonNode> verdicts = new HashMap<>();
        review.path("degerlendirmeler").forEach(item -> verdicts.put(item.path("id").asText(), item));
        return runs.stream().map(run -> {
            if (run.matched()) {
                return run;
            }
            JsonNode verdict = verdicts.get(run.scenario().id());
            if (verdict == null) {
                return run.withVerdict("BELIRSIZ", "LLM bu senaryo için değerlendirme yapmadı.");
            }
            return run.withVerdict(verdict.path("karar").asText(), verdict.path("aciklama").asText());
        }).toList();
    }

    private String coveragePrompt(String requirements, TraceabilityMatrix matrix) {
        String requirementPart = requirements.substring(
                requirements.indexOf("## Gereksinimler"), requirements.indexOf("## Adresler"));
        String untested = matrix.untested().isEmpty() ? "yok" : String.join(", ", matrix.untested());
        return """
                Aşağıda eventify adlı Spring Boot web uygulamasının gereksinimleri ve izlenebilirlik matrisi var.
                Matris, her gereksinimi doğrulayan testleri gösterir; testlerdeki @Tag etiketlerinden çıkarıldı.

                Testi olmayan gereksinimler (%s) zaten EKSIK sayıldı, onları değerlendirme.
                Diğer her gereksinim için kabul kriterlerini o gereksinimin testleriyle karşılaştır:
                - Her kabul kriteri en az bir test adında açıkça karşılanıyorsa durum TESTLI olur.
                - Karşılanmayan kriter varsa durum ZAYIF olur ve eksik alanına o kriteri yaz. Emin değilsen ZAYIF yaz.

                Cevabın şu JSON biçiminde olsun:
                {"gereksinimler":[{"kod":"F-01","durum":"TESTLI","eksik":"test edilmeyen kabul kriteri, yoksa boş"}],"ozet":"kapsam hakkında 2-3 cümle"}

                %s
                ## İzlenebilirlik matrisi (gereksinim: onu doğrulayan testler)
                %s
                """.formatted(untested, requirementPart, matrix.describe());
    }

    private JsonNode mergeCoverage(TraceabilityMatrix matrix, JsonNode llmCoverage) {
        Map<String, JsonNode> answers = new HashMap<>();
        llmCoverage.path("gereksinimler").forEach(item -> answers.put(item.path("kod").asText(), item));
        ObjectNode merged = new ObjectMapper().createObjectNode();
        ArrayNode items = merged.putArray("gereksinimler");
        for (String code : matrix.requirements()) {
            ObjectNode item = items.addObject().put("kod", code);
            ArrayNode tests = item.putArray("ilgiliTestler");
            matrix.testFilesOf(code).forEach(tests::add);
            if (matrix.testsOf(code).isEmpty()) {
                item.put("durum", "EKSIK").put("eksik", "Bu gereksinimi doğrulayan test yok.");
            } else {
                JsonNode answer = answers.get(code);
                boolean complete = answer != null && answer.path("durum").asText().equals("TESTLI");
                item.put("durum", complete ? "TESTLI" : "ZAYIF")
                        .put("eksik", answer == null ? "LLM bu gereksinimi değerlendirmedi." : answer.path("eksik").asText());
            }
        }
        String untested = matrix.untested().isEmpty()
                ? "İzlenebilirlik matrisine göre bütün gereksinimlerin en az bir testi var."
                : "İzlenebilirlik matrisine göre testi olmayan gereksinimler: " + String.join(", ", matrix.untested()) + ".";
        merged.put("ozet", untested + " " + llmCoverage.path("ozet").asText());
        return merged;
    }

    static int scenarioCount(int answerBudget) {
        return Math.max(MIN_SCENARIOS, Math.min(MAX_SCENARIOS, (answerBudget - 500) / TOKENS_PER_SCENARIO));
    }

    private String scenarioPrompt(String requirements, String testData, String gaps, int count) {
        return """
                eventify uygulaması şu anda çalışıyor. Aşağıdaki gereksinimler, adres tablosu ve test verisine göre uygulamaya HTTP isteğiyle gönderilecek %d test senaryosu üret.

                Öncelik ver: önceki analizde eksik veya zayıf bulunan gereksinimler (%s), rol yetkileri, iş kuralı sınır değerleri, geçersiz girdiler, başkasının kaydına erişim ve CSRF koruması.

                Kurallar:
                - Yalnızca adres tablosundaki adresleri ve test verisindeki id'leri kullan.
                - Her senaryo test verisinin aşağıdaki ilk hali üzerinde ayrı çalıştırılır, senaryolar birbirini etkilemez.
                - beklenenDurum ve beklenenYonlendirme değerlerini adres tablosunda o isteğin satırından al. Satırda yazmayan durumlarda genel kuralları uygula.
                - rol değerleri: ZIYARETCI, MUSTERI, MUSTERI2, ORGANIZATOR, ORGANIZATOR2, ADMIN. Ajan isteği göndermeden önce bu rolle giriş yapar.
                - Her senaryo tek bir HTTP isteğidir. metod GET veya POST olur. form alanındaki her değer bir dizidir, örneğin {"seats":["A3","A4"]}.
                - csrf false ise istek CSRF anahtarı olmadan gönderilir.
                - beklenenDurum 200, 302, 400, 403 veya 404 olur. 302 bekliyorsan beklenenYonlendirme alanına yönlendirilen yolu yaz, örneğin "/tickets". Değilse null yaz.
                - Kullanıcı kilitleme ve rol değiştirme senaryolarında yalnızca YEDEK kullanıcıyı, silme senaryolarında yalnızca "Silinecek Etkinlik" ve "Boş Kategori" kayıtlarını hedef al.
                - Yetki, güvenlik ve parayla ilgili senaryolarda kritik true olsun.

                Cevabın şu JSON biçiminde olsun:
                {"senaryolar":[{"id":"S1","baslik":"kısa başlık","gereksinim":"F-11","rol":"ORGANIZATOR","metod":"POST","yol":"/events/1/hold","form":{"seats":["A3"]},"csrf":true,"beklenenDurum":403,"beklenenYonlendirme":null,"kritik":true,"gerekce":"neden bu sonucu bekliyorsun"}]}

                %s
                ## Test verisi
                %s
                """.formatted(count, gaps, requirements, testData);
    }

    private String reviewPrompt(String addresses, String testData, List<ScenarioRun> mismatched, AddressTable addressTable) {
        String list = mismatched.stream().map(run -> "- " + run.scenario().id() + " " + run.scenario().title()
                        + " | rol: " + run.scenario().role()
                        + " | istek: " + run.scenario().request()
                        + " | beklenen: " + run.scenario().expected()
                        + " | gerçek: " + run.actual()
                        + " | sayfadaki metinler: " + run.pageInfo()
                        + " | senaryonun gerekçesi: " + run.scenario().reason()
                        + " | adres tablosundaki satır: " + addressTable.rowsFor(run.scenario().method(), run.scenario().path()))
                .collect(Collectors.joining("\n"));
        return """
                Aşağıdaki senaryolarda beklenen sonuç ile uygulamanın verdiği gerçek cevap farklı çıktı. Her senaryo test verisinin ilk hali üzerinde ayrı çalıştırıldı.
                Her senaryonun yanında isteğin adres tablosundaki satırı verildi. O satırdaki beklenen sonuç genel kurallardan önce gelir. Satırdaki durumlardan hangisinin bu isteğe uyduğunu test verisine bakarak seç. Gerçek sonuç o duruma uyuyorsa karar BEKLENTI_HATASI olur.
                UYGULAMA_HATASI: uygulama gereksinime aykırı davranıyor.
                BEKLENTI_HATASI: senaryodaki beklenti yanlış, uygulamanın davranışı gereksinime uygun.

                Karar vermeden önce her senaryo için şu kanıtları yaz: isteği hangi rol gönderdi, istekteki kayıt (koltuk, bilet, etkinlik, bildirim, yorum, kupon) test verisinde kime ait, adres tablosundaki satır bu istek için ne bekliyor.
                UYGULAMA_HATASI kararını yalnızca gerçek sonuç bu satıra veya test verisine açıkça aykırıysa ver.

                Cevabın şu JSON biçiminde olsun:
                {"degerlendirmeler":[{"id":"S1","istegiYapan":"MUSTERI2","kayitSahibi":"A2 koltuğu MUSTERI2 adına ayrılmış","adresSatiri":"POST /events/{id}/hold: başarılı 302 /checkout/{id}","karar":"BEKLENTI_HATASI","aciklama":"1-2 cümle gerekçe"}]}

                ## Farklı çıkan senaryolar
                %s

                %s
                ## Test verisi
                %s
                """.formatted(list, addresses, testData);
    }

    private String recheckPrompt(String requirements, String testData, List<ScenarioRun> claimedBugs, AddressTable addressTable) {
        String list = claimedBugs.stream().map(run -> "- " + run.scenario().id() + " " + run.scenario().title()
                        + " | rol: " + run.scenario().role()
                        + " | istek: " + run.scenario().request()
                        + " | beklenen: " + run.scenario().expected()
                        + " | gerçek: " + run.actual()
                        + " | önceki karar: " + run.explanation()
                        + " | adres tablosundaki satır: " + addressTable.rowsFor(run.scenario().method(), run.scenario().path()))
                .collect(Collectors.joining("\n"));
        return """
                Önceki adımda aşağıdaki senaryolar için UYGULAMA_HATASI kararı verildi. Bu kararları bağımsız olarak yeniden kontrol et.
                Her senaryo için gereksinim belgesinde uygulamanın verdiği gerçek sonucu açıkça doğru kılan bir cümle ara. Önce senaryonun yanında verilen adres satırına bak, test verisine göre bu isteğe uyan durumu bul ve o kısmı kopyala (örneğin Ayırma yoksa: `302 /events/{id}`).
                Cümlede gerçek sonucun durum kodu (örneğin 302) geçmeli; yalnızca senaryonun beklentisini anlatan cümle sayılmaz.
                Bulursan o cümleyi belgeden kelimesi kelimesine kopyala ve karar BEKLENTI_HATASI olsun.
                Bulamazsan destekleyenCumle boş kalsın ve karar UYGULAMA_HATASI olsun. Cümle uydurma, kopyaladığın cümle belgede birebir aranacak.

                Cevabın şu JSON biçiminde olsun:
                {"kontroller":[{"id":"S1","destekleyenCumle":"belgeden birebir kopyalanan cümle veya boş","karar":"BEKLENTI_HATASI","aciklama":"1 cümle gerekçe"}]}

                ## Uygulama hatası denen senaryolar
                %s

                %s
                ## Test verisi
                %s
                """.formatted(list, requirements, testData);
    }

    private List<ScenarioRun> applyRecheck(List<ScenarioRun> runs, JsonNode recheck, String requirements) {
        Map<String, JsonNode> answers = new HashMap<>();
        recheck.path("kontroller").forEach(item -> answers.put(item.path("id").asText(), item));
        String document = normalize(requirements);
        return runs.stream().map(run -> {
            JsonNode answer = answers.get(run.scenario().id());
            if (!run.appBug() || answer == null || !answer.path("karar").asText().equals("BEKLENTI_HATASI")) {
                return run;
            }
            String quote = answer.path("destekleyenCumle").asText().trim();
            if (quote.length() < 20 || !document.contains(normalize(quote))) {
                return run.withVerdict(run.verdict(), run.explanation()
                        + " İkinci kontrolde gösterilen cümle belgede bulunamadı, karar değişmedi.");
            }
            if (!quote.contains(String.valueOf(run.status()))) {
                return run.withVerdict(run.verdict(), run.explanation()
                        + " İkinci kontrolde gösterilen cümle gerçek sonucu (" + run.status() + ") anlatmıyor, karar değişmedi.");
            }
            return run.withVerdict("BEKLENTI_HATASI",
                    "İkinci kontrolde belgede bu sonucu doğru kılan kural bulundu: \"" + quote + "\"");
        }).toList();
    }

    private static String normalize(String text) {
        return text.replace("`", "").replace("*", "").replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);
    }

    private String gaps(JsonNode coverage) {
        List<String> codes = new ArrayList<>();
        coverage.path("gereksinimler").forEach(item -> {
            if (!item.path("durum").asText().equals("TESTLI")) {
                codes.add(item.path("kod").asText());
            }
        });
        return codes.isEmpty() ? "yok" : String.join(", ", codes);
    }

    private static String pageText(String body) {
        Matcher matcher = PAGE_TEXT.matcher(body);
        List<String> texts = new ArrayList<>();
        while (matcher.find() && texts.size() < 4) {
            String text = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (!text.isBlank()) {
                texts.add(text.trim());
            }
        }
        return String.join(" / ", texts);
    }

    private static String query(Map<String, List<String>> form) {
        if (form.isEmpty()) {
            return "";
        }
        List<String> pairs = new ArrayList<>();
        form.forEach((name, values) -> values.forEach(value -> pairs.add(
                name + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8))));
        return "?" + String.join("&", pairs);
    }

    private String seedTestData() {
        ticketRepository.deleteAll();
        eventRepository.deleteAll();
        venueRepository.deleteAll();
        artistRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
        couponRepository.deleteAll();

        User admin = user("Ajan Admin", "admin@ajan.test", Role.ADMIN, "ADMIN");
        User ayse = user("Ayşe Organizatör", "ayse@ajan.test", Role.ORGANIZER, "ORGANIZATOR");
        User mehmet = user("Mehmet Organizatör", "mehmet@ajan.test", Role.ORGANIZER, "ORGANIZATOR2");
        User can = user("Can Müşteri", "can@ajan.test", Role.USER, "MUSTERI");
        User ela = user("Ela Müşteri", "ela@ajan.test", Role.USER, "MUSTERI2");
        User yedek = user("Yedek Kullanıcı", "yedek@ajan.test", Role.USER, null);

        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Category konser = categoryRepository.save(new Category("Konser", "kategori-konser.jpg"));
        Category bos = categoryRepository.save(new Category("Boş Kategori", "panel-isiklar.jpg"));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", null));
        Artist orkestra = artistRepository.save(new Artist("Caz Orkestrası", null));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 5, 10));
        Venue liman = venueRepository.save(new Venue("Liman Sahnesi", "İzmir", 4, 8));

        LocalDateTime now = LocalDateTime.now();
        Event hamlet = eventRepository.save(new Event("Hamlet", null, tiyatro, kent, gar, ayse, now.plusDays(5), 300));
        Event caz = eventRepository.save(new Event("Caz Gecesi", null, konser, orkestra, liman, mehmet, now.plusDays(3), 450));
        Event yarin = eventRepository.save(new Event("Yarınki Konser", null, konser, orkestra, gar, ayse, now.plusHours(20), 200));
        Event ucretsiz = eventRepository.save(new Event("Ücretsiz Konser", null, konser, orkestra, liman, ayse, now.plusDays(2), 0));
        Event silinecek = eventRepository.save(new Event("Silinecek Etkinlik", null, tiyatro, kent, gar, ayse, now.plusDays(9), 100));
        Event gecmis = eventRepository.save(new Event("Geçmiş Oyun", null, tiyatro, kent, gar, ayse, now.minusDays(2), 150));

        Ticket hamletTicket = paidTicket(hamlet, can, "A1", now);
        Ticket yarinTicket = paidTicket(yarin, can, "B1", now);
        ticketRepository.save(new Ticket(hamlet, ela, "A2", now, now.plusMinutes(10)));
        artistFollowRepository.save(new ArtistFollow(can, kent, now));
        categoryFollowRepository.save(new CategoryFollow(can, tiyatro, now));
        Notification notification = notificationRepository.save(new Notification(can, hamlet,
                "Takip ettiğin Kent Tiyatrosu için yeni etkinlik: Hamlet", now));
        paidTicket(gecmis, can, "C1", now.minusDays(5));
        paidTicket(gecmis, ela, "C2", now.minusDays(5));
        Review elaReview = reviewRepository.save(new Review(ela, gecmis, 3, "Fena değildi.", now.minusDays(1)));
        Coupon ajan20 = couponRepository.save(new Coupon("AJAN20", 20, 10, now.toLocalDate().plusDays(10), now));
        Coupon kapali10 = new Coupon("KAPALI10", 10, 10, now.toLocalDate().plusDays(10), now);
        kapali10.setActive(false);
        couponRepository.save(kapali10);
        Coupon eski15 = couponRepository.save(new Coupon("ESKI15", 15, 10, now.toLocalDate().minusDays(1), now));

        return """
                Bugün: %s
                Kullanıcılar (rol kodu: ad, kullanıcı id):
                - ADMIN: %s, id=%d
                - ORGANIZATOR: %s, id=%d
                - ORGANIZATOR2: %s, id=%d
                - MUSTERI: %s, id=%d
                - MUSTERI2: %s, id=%d
                - YEDEK: %s, id=%d. Bu hesapla giriş yapılmaz, yalnızca admin işlemlerinde hedef olur.
                Kategoriler: Tiyatro id=%d, Konser id=%d, Boş Kategori id=%d (içinde etkinlik yok)
                Sanatçılar: Kent Tiyatrosu id=%d, Caz Orkestrası id=%d
                Mekanlar: Gar Sahnesi (Ankara) id=%d, 5 sıra x 10 koltuk (A1-E10); Liman Sahnesi (İzmir) id=%d, 4 sıra x 8 koltuk (A1-D8)
                Etkinlikler:
                - id=%d Hamlet: ORGANIZATOR'ün, Gar Sahnesi, 5 gün sonra, 300 TL. A1 koltuğu MUSTERI'ye satıldı (bilet id=%d). A2 koltuğu MUSTERI2 adına 10 dakikalığına ayrıldı, henüz ödenmedi: A2'yi MUSTERI2 tekrar seçebilir, diğer müşteriler seçemez. Test verisindeki tek ödenmemiş ayırma budur: MUSTERI'nin hiçbir etkinlikte ödenmemiş ayırması yoktur, MUSTERI2'nin de Hamlet dışında yoktur.
                - id=%d Caz Gecesi: ORGANIZATOR2'nin, Liman Sahnesi, 3 gün sonra, 450 TL.
                - id=%d Yarınki Konser: ORGANIZATOR'ün, Gar Sahnesi, 20 saat sonra, 200 TL. B1 koltuğu MUSTERI'ye satıldı (bilet id=%d).
                - id=%d Ücretsiz Konser: ORGANIZATOR'ün, Liman Sahnesi, 2 gün sonra, ücretsiz.
                - id=%d Silinecek Etkinlik: ORGANIZATOR'ün, Gar Sahnesi, 9 gün sonra, bileti yok.
                - id=%d Geçmiş Oyun: ORGANIZATOR'ün, Gar Sahnesi, 2 gün önce yapıldı. C1 koltuğu MUSTERI'ye satıldı, MUSTERI bu etkinliği henüz değerlendirmedi. C2 koltuğu MUSTERI2'ye satıldı, MUSTERI2 3 puanlı bir yorum bıraktı (yorum id=%d).
                Kuponlar: AJAN20 (yüzde 20, geçerli, 10 kullanım hakkı, hiç kullanılmadı) id=%d; KAPALI10 (yüzde 10, admin kapattı) id=%d; ESKI15 (yüzde 15, süresi dün doldu) id=%d.
                Siparişler: test verisindeki biletler sipariş kaydı olmadan oluşturuldu, bu yüzden başlangıçta kimsenin siparişi yok. Yeni ödeme yapılınca sipariş oluşur.
                Takip: MUSTERI, Kent Tiyatrosu sanatçısını ve Tiyatro kategorisini takip ediyor. MUSTERI'nin Hamlet için okunmamış bir bildirimi var (bildirim id=%d). MUSTERI2'nin takibi ve bildirimi yok.
                Etkinlik formunda kullanılabilecek görseller: rock-konser.jpg, opera.jpg, bale.jpg
                """.formatted(now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                admin.getFullName(), admin.getId(), ayse.getFullName(), ayse.getId(),
                mehmet.getFullName(), mehmet.getId(), can.getFullName(), can.getId(),
                ela.getFullName(), ela.getId(), yedek.getFullName(), yedek.getId(),
                tiyatro.getId(), konser.getId(), bos.getId(), kent.getId(), orkestra.getId(),
                gar.getId(), liman.getId(),
                hamlet.getId(), hamletTicket.getId(), caz.getId(), yarin.getId(), yarinTicket.getId(),
                ucretsiz.getId(), silinecek.getId(), gecmis.getId(), elaReview.getId(),
                ajan20.getId(), kapali10.getId(), eski15.getId(), notification.getId());
    }

    private void saveSnapshot() throws IOException {
        Files.createDirectories(SNAPSHOT.getParent());
        jdbcTemplate.execute("SCRIPT TO '" + snapshotPath() + "'");
    }

    private void restoreSnapshot() {
        jdbcTemplate.execute("DROP ALL OBJECTS");
        jdbcTemplate.execute("RUNSCRIPT FROM '" + snapshotPath() + "'");
    }

    private static String snapshotPath() {
        return SNAPSHOT.toAbsolutePath().toString().replace('\\', '/');
    }

    private User user(String fullName, String email, Role role, String roleCode) {
        User user = userRepository.save(new User(fullName, email, passwordEncoder.encode(PASSWORD), role));
        if (roleCode != null) {
            accounts.put(roleCode, email);
        }
        return user;
    }

    private Ticket paidTicket(Event event, User owner, String seat, LocalDateTime now) {
        Ticket ticket = new Ticket(event, owner, seat, now, now.plusMinutes(10));
        ticket.markPaid("EVT-AJAN-" + seat, now);
        return ticketRepository.save(ticket);
    }
}
