package com.eventify.config;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

@Component
@Profile("!test")
@Order(2)
public class DemoCatalogInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoCatalogInitializer.class);

    private final CategoryRepository categoryRepository;
    private final ArtistRepository artistRepository;
    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoCatalogInitializer(CategoryRepository categoryRepository, ArtistRepository artistRepository,
                                  VenueRepository venueRepository, EventRepository eventRepository,
                                  UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Optional<User> demoOrganizer = userRepository.findByEmailIgnoreCase("organizer@eventify.local");
        if (demoOrganizer.isEmpty()) {
            log.warn("Demo organizatör olmadığı için örnek etkinlikler oluşturulmadı");
            return;
        }
        User demo = demoOrganizer.get();
        User anadolu = userRepository.findByEmailIgnoreCase("anadolu@eventify.local")
                .orElseGet(() -> userRepository.save(new User("Anadolu Organizasyon", "anadolu@eventify.local",
                        passwordEncoder.encode(UUID.randomUUID().toString()), Role.ORGANIZER)));

        Category konser = category("Konser", "kategori-konser.jpg");
        Category tiyatro = category("Tiyatro", "kategori-tiyatro.jpg");
        Category standup = category("Stand-up", "kategori-standup.jpg");
        Category festival = category("Festival", "kategori-festival.jpg");
        Category aile = category("Aile", "panel-isiklar.jpg");
        Category spor = category("Spor", "spor-arena.jpg");
        Category klasik = category("Klasik Müzik", "klasik-orkestra.jpg");
        Category dans = category("Dans", "bale.jpg");

        Artist sezen = artist("Sezen Aksu", "Türk pop müziğinin en sevilen şarkıcı ve söz yazarlarından.");
        Artist tarkan = artist("Tarkan", "Türk pop müziğini dünyaya tanıtan şarkıcı.");
        Artist muratBoz = artist("Murat Boz", "Dans ve pop şarkılarıyla tanınan şarkıcı.");
        Artist ebru = artist("Ebru Gündeş", "Güçlü sesi ve duygusal şarkılarıyla tanınan şarkıcı.");
        Artist emircan = artist("Emircan İğrek", "Kendi yazdığı şarkılarla tanınan şarkıcı ve söz yazarı.");
        Artist sila = artist("Sıla", "Pop müziğin sevilen şarkıcı ve söz yazarlarından.");
        Artist mabel = artist("Mabel Matiz", "Kendine özgü tarzıyla tanınan şarkıcı ve söz yazarı.");
        Artist duman = artist("Duman", "Türk rock müziğinin sevilen gruplarından.");
        Artist manga = artist("Manga", "Rock ile elektronik müziği birleştiren grup.");
        Artist sertab = artist("Sertab Erener", "2003 Eurovision Şarkı Yarışması'nı kazanan pop şarkıcısı.");
        Artist melike = artist("Melike Şahin", "Şarkıcı ve söz yazarı.");
        Artist kenan = artist("Kenan Doğulu", "Pop şarkıcısı, söz yazarı ve besteci.");
        Artist resul = artist("Resul Dindar", "Karadeniz ezgileriyle tanınan şarkıcı.");
        Artist mahmut = artist("Mahmut Orhan", "Elektronik müzik prodüktörü ve DJ.");
        Artist tolga = artist("Tolga Çevik", "Seyirciyle doğaçlama gösterileriyle tanınan komedyen ve oyuncu.");
        Artist cem = artist("Cem Yılmaz", "Stand-up gösterileriyle tanınan komedyen, oyuncu ve yönetmen.");
        Artist ata = artist("Ata Demirer", "Komedyen ve oyuncu.");
        Artist hasan = artist("Hasan Can Kaya", "Stand-up gösterileriyle tanınan komedyen.");
        Artist sehirTiyatro = artist("İstanbul Şehir Tiyatroları", "Klasik ve modern oyunları sahneleyen tiyatro kurumu.");
        Artist borusan = artist("Borusan İstanbul Filarmoni Orkestrası", "İstanbul merkezli senfoni orkestrası.");
        Artist cso = artist("Cumhurbaşkanlığı Senfoni Orkestrası", "Türkiye'nin köklü senfoni orkestrası.");
        Artist idob = artist("İstanbul Devlet Opera ve Balesi", "Opera ve bale eserleri sahneleyen kurum.");
        Artist anadoluAtesi = artist("Anadolu Ateşi", "Anadolu halk danslarını modern bir gösteriyle sahneleyen dans topluluğu.");
        Artist yildizlar = artist("Anadolu Yıldızları", "Gösteri maçlarıyla tanınan basketbol takımı.");
        Artist kiyi = artist("Kıyı Futbol Kulübü", "Karadeniz'in genç futbol kulübü.");
        Artist bisiklet = artist("Ege Bisiklet Kulübü", "Şehir içi ve doğa bisiklet turları düzenleyen kulüp.");
        Artist kosu = artist("Kent Koşu Kulübü", "Her seviyeden koşucunun katıldığı şehir koşuları düzenleyen kulüp.");
        Artist ring = artist("Ring Akademi", "Amatör boks müsabakaları düzenleyen spor kulübü.");
        Artist masal = artist("Masal Sahnesi", "Çocuklar ve aileler için masal uyarlamaları sahneleyen tiyatro.");

        Venue harbiye = venue("Harbiye Cemil Topuzlu Açıkhava Tiyatrosu", "İstanbul", 20, 28);
        Venue vwArena = venue("Volkswagen Arena", "İstanbul", 20, 28);
        Venue zorlu = venue("Zorlu PSM", "İstanbul", 16, 28);
        Venue kucukciftlik = venue("KüçükÇiftlik Park", "İstanbul", 20, 28);
        Venue bostanci = venue("Bostancı Gösteri Merkezi", "İstanbul", 14, 26);
        Venue akm = venue("Atatürk Kültür Merkezi", "İstanbul", 16, 28);
        Venue muhsinErtugrul = venue("Harbiye Muhsin Ertuğrul Sahnesi", "İstanbul", 12, 24);
        Venue haldunTaner = venue("Kadıköy Haldun Taner Sahnesi", "İstanbul", 10, 20);
        Venue moda = venue("Moda Sahnesi", "İstanbul", 8, 16);
        Venue atolye = venue("Atölye Sahne", "İstanbul", 6, 10);
        Venue aoc = venue("Atatürk Orman Çiftliği", "Ankara", 20, 28);
        Venue ccsoAda = venue("CSO Ada Ankara", "Ankara", 16, 28);
        Venue congresium = venue("ATO Congresium", "Ankara", 16, 28);
        Venue ankaraSpor = venue("Ankara Spor Salonu", "Ankara", 14, 28);
        Venue kulturpark = venue("İzmir Kültürpark Açıkhava Tiyatrosu", "İzmir", 18, 28);
        Venue kordon = venue("Kordon Açıkhava", "İzmir", 12, 26);
        Venue aspendos = venue("Aspendos Antik Tiyatrosu", "Antalya", 16, 28);
        Venue kaleici = venue("Kaleiçi Açıkhava", "Antalya", 12, 24);
        Venue merinos = venue("Merinos AKKM", "Bursa", 14, 24);
        Venue fuar = venue("Fuar Alanı", "Bursa", 12, 24);
        Venue uludag = venue("Uludağ Kültür Merkezi", "Bursa", 10, 18);
        Venue karadeniz = venue("Karadeniz Arena", "Trabzon", 12, 24);
        Venue kale = venue("Kale Sahnesi", "Gaziantep", 8, 16);
        Venue mevlana = venue("Mevlana Kültür Merkezi", "Konya", 16, 26);
        Venue merkezPark = venue("Merkez Park Amfi Tiyatro", "Adana", 14, 26);
        Venue haller = venue("Haller Gençlik Merkezi", "Eskişehir", 14, 24);
        Venue atakum = venue("Atakum Açıkhava Tiyatrosu", "Samsun", 12, 24);
        Venue kadirHas = venue("Kadir Has Kongre Merkezi", "Kayseri", 14, 24);
        Venue mersinKultur = venue("Mersin Kültür Merkezi", "Mersin", 14, 24);

        event("Tolga Çevik ile Doğaçlama", "Tolga Çevik seyirciden gelen önerilerle sahnede doğaçlama yapıyor. Her gece başka bir gösteri.", standup, tolga, bostanci, demo, 0, "21:30", 2200, 1600, 1000, "standup-sahne.jpg");
        event("Mahmut Orhan Elektronik Gece", "Gece yarısından sonra başlayan, ışık ve görsel şovla süren elektronik müzik gecesi.", konser, mahmut, kucukciftlik, demo, 1, "23:30", 2500, 1800, 1200, "dj-gecesi.jpg");
        event("Emircan İğrek Akustik", "Emircan İğrek sevilen şarkılarını sade ve akustik düzenlemelerle söylüyor.", konser, emircan, zorlu, demo, 2, "21:00", 3500, 2400, 1500, "akustik-gitar.jpg");
        event("Basketbol: Anadolu Yıldızları Gösteri Maçı", "Smaç yarışması, üçlük atışları ve devre arasında sürpriz gösteriler.", spor, yildizlar, ankaraSpor, anadolu, 2, "19:00", 750, 450, 250, "spor-basketbol.jpg");
        event("Murat Boz Konseri", "Murat Boz dans şarkılarıyla KüçükÇiftlik Park'ta. Konfeti ve ışık şovu eşliğinde.", konser, muratBoz, kucukciftlik, demo, 3, "21:00", 4500, 3000, 1900, "konser-konfeti.jpg");
        event("Masal Sahnesi: Pinokyo", "Yalan söyledikçe burnu uzayan Pinokyo'nun maceraları, şarkılarla.", aile, masal, uludag, demo, 3, "14:00", 450, 400, 350, "tiyatro-salon.jpg");
        event("Hamlet", "Shakespeare'in ölümsüz eseri. Oyun bir ara ile yaklaşık 2,5 saat sürer.", tiyatro, sehirTiyatro, muhsinErtugrul, demo, 4, "20:30", 192, 160, 160, null);
        event("Melike Şahin Konseri", "Melike Şahin sevilen şarkılarıyla Bostancı'da.", konser, melike, bostanci, demo, 5, "21:00", 3200, 2200, 1400, "konser-sahne.jpg");
        event("Kıyı FK Gösteri Maçı", "Kıyı Futbol Kulübü'nün taraftarlarla buluştuğu gösteri maçı. Giriş ücretsizdir.", spor, kiyi, karadeniz, anadolu, 5, "14:00", 0, 0, 0, "spor-futbol.jpg");
        event("Hasan Can Kaya Stand-up", "Hasan Can Kaya'dan yeni hikayeler. 16 yaş ve üzeri için uygundur.", standup, hasan, moda, demo, 6, "21:30", 1800, 1400, 1100, "standup-neon.jpg");
        event("Sihirli Orman", "Çocuklar ve aileler için müzikli bir masal oyunu. Giriş ücretsizdir, koltuk ayırmak yeterli.", aile, masal, atolye, demo, 6, "14:00", 0, 0, 0, null);
        event("Yeni Yıl Senfonisi", "Strauss valsleri ve film müzikleriyle yeni yıla merhaba.", klasik, borusan, zorlu, demo, 7, "20:00", 2400, 1600, 900, "klasik-orkestra.jpg");
        event("Sıla Açıkhava Konseri", "Sıla yıldızların altında, Kültürpark Açıkhava'da.", konser, sila, kulturpark, anadolu, 8, "21:00", 4200, 2900, 1800, "konser-sahne.jpg");
        event("Anadolu Ateşi Dans Gösterisi", "Anadolu'nun halk dansları ışık ve müzikle büyük bir gösteride.", dans, anadoluAtesi, harbiye, demo, 9, "21:00", 3500, 2400, 1500, "dans.jpg");
        event("Kış Festivali", "Gün boyu müzik, yemek alanları ve sürpriz konuklar. Akşam Mahmut Orhan sahnede.", festival, mahmut, fuar, demo, 9, "18:00", 2200, 1500, 1500, null);
        event("Kuğu Gölü", "Çaykovski'nin ünlü balesi Atatürk Kültür Merkezi'nde.", dans, idob, akm, demo, 10, "20:00", 750, 500, 300, "bale.jpg");
        event("Masal Sahnesi: Keloğlan", "Keloğlan'ın akıl dolu maceraları. Çocuklar için ücretsiz gösteri.", aile, masal, kale, anadolu, 10, "13:00", 0, 0, 0, null);
        event("Emircan İğrek Ankara", "Emircan İğrek turnesinin Ankara durağı.", konser, emircan, congresium, anadolu, 11, "21:00", 3000, 2000, 1300, "akustik-gitar.jpg");
        event("Sezen Aksu Harbiye Konseri", "Sezen Aksu yıllara yayılan şarkılarıyla Harbiye Açıkhava'da. Kapılar 19:30'da açılır.", konser, sezen, harbiye, demo, 12, "21:00", 9000, 5500, 3400, "konser-sahne.jpg");
        event("Ege Bisiklet Turu", "Kordon boyunca 25 km'lik keyifli bir sürüş. Katılım ücretsizdir, kask zorunludur.", spor, bisiklet, kordon, demo, 12, "09:00", 0, 0, 0, "spor-bisiklet.jpg");
        event("Mabel Matiz Konseri", "Mabel Matiz sevilen şarkıları ve sahne şovuyla Zorlu PSM'de.", konser, mabel, zorlu, demo, 13, "21:00", 3600, 2500, 1600, "konser-konfeti.jpg");
        event("Carmen", "Bizet'nin tutku dolu operası Atatürk Kültür Merkezi'nde.", klasik, idob, akm, demo, 14, "20:00", 700, 450, 300, "opera.jpg");
        event("Murat Boz İzmir", "Murat Boz yaz şarkılarıyla İzmir'de.", konser, muratBoz, kulturpark, anadolu, 15, "21:30", 4000, 2750, 1750, "konser-konfeti.jpg");
        event("Ebru Gündeş Harbiye Konseri", "Ebru Gündeş sevilen şarkılarıyla Harbiye Açıkhava'da.", konser, ebru, harbiye, demo, 16, "21:00", 7500, 4500, 2800, "konser-sahne.jpg");
        event("All-Star Basketbol Gecesi", "Ligin yıldız oyuncuları aynı sahada. Smaç ve üçlük yarışmaları dahil.", spor, yildizlar, vwArena, demo, 17, "20:00", 2500, 1200, 600, "spor-arena.jpg");
        event("Barok Akşamları", "Bach ve Vivaldi'nin sevilen eserleri CSO Ada Ankara'da.", klasik, cso, ccsoAda, anadolu, 18, "19:30", 400, 300, 200, "klasik-orkestra.jpg");
        event("Tolga Çevik Ankara", "Tolga Çevik'in doğaçlama gösterisi Ankara'da.", standup, tolga, congresium, anadolu, 19, "21:00", 2000, 1500, 950, "standup-sahne.jpg");
        event("Martı", "Çehov'un klasiği küçük sahnede, seyirciye çok yakın bir deneyim.", tiyatro, sehirTiyatro, haldunTaner, demo, 20, "20:00", 192, 160, 160, "tiyatro-salon.jpg");
        event("Tarkan Volkswagen Arena", "Tarkan yılın en büyük konserlerinden biriyle Volkswagen Arena'da.", konser, tarkan, vwArena, demo, 20, "21:00", 12600, 7875, 3675, "konser-konfeti.jpg");
        event("Ege Müzik Festivali", "İki sahnede konserler, gün batımına kadar müzik. Kapanışta Duman sahnede.", festival, duman, kulturpark, demo, 21, "16:00", 3500, 2500, 1750, "festival-gunbatimi.jpg");
        event("Kent Koşusu 10K", "Kaleiçi'nden başlayan 10 km'lik şehir koşusu. Her katılımcıya madalya verilir.", spor, kosu, kaleici, anadolu, 22, "08:30", 350, 350, 350, "spor-kosu.jpg");
        event("Kenan Doğulu Bursa", "Kenan Doğulu sevilen şarkılarıyla Bursa'da.", konser, kenan, merinos, anadolu, 24, "21:00", 3000, 2000, 1300, "konser-sahne.jpg");
        event("Kuğu Gölü Ankara", "Kuğu Gölü bu kez Ankara'da, CSO Ada sahnesinde.", dans, idob, ccsoAda, anadolu, 24, "20:00", 700, 450, 300, "bale.jpg");
        event("Cem Yılmaz Stand-up", "Cem Yılmaz yeni gösterisiyle Zorlu PSM'de.", standup, cem, zorlu, demo, 25, "21:00", 4400, 2800, 1500, "standup-neon.jpg");
        event("Karadeniz Yayla Festivali", "Kemençe, horon ve yöresel lezzetlerle dolu bir gün. Akşam Resul Dindar sahnede.", festival, resul, karadeniz, anadolu, 26, "15:00", 900, 650, 450, null);
        event("Sezen Aksu Ankara Konseri", "Sezen Aksu Atatürk Orman Çiftliği'nde açık hava konseri veriyor.", konser, sezen, aoc, anadolu, 27, "21:00", 8500, 5000, 3000, "konser-sahne.jpg");
        event("Ring Gecesi: Boks Şampiyonası", "Amatör boks şampiyonasının final maçları.", spor, ring, ankaraSpor, demo, 28, "20:00", 900, 500, 300, "spor-boks.jpg");
        event("Opera Gala", "Ünlü operalardan en sevilen aryalar tek gecede.", klasik, idob, akm, demo, 31, "20:00", 800, 550, 350, "opera.jpg");
        event("Sertab Erener Aspendos", "Sertab Erener antik tiyatroda, yıldızların altında.", konser, sertab, aspendos, anadolu, 31, "21:30", 5000, 3200, 2000, "konser-sahne.jpg");
        event("Manga Konseri", "Manga rock ve elektronik şarkılarıyla Bostancı'da.", konser, manga, bostanci, demo, 33, "21:00", 2800, 1900, 1200, "rock-konser.jpg");
        event("Duman Rock Gecesi", "Duman sevilen şarkılarıyla Atatürk Orman Çiftliği'nde.", konser, duman, aoc, anadolu, 35, "21:00", 4200, 2900, 2100, "rock-konser.jpg");
        event("Ata Demirer İzmir", "Ata Demirer'in gösterisi İzmir Kültürpark Açıkhava'da.", standup, ata, kulturpark, anadolu, 40, "21:00", 3000, 2000, 1250, "standup-sahne.jpg");
        event("Sertab Erener Konya", "Sertab Erener sevilen şarkılarıyla Mevlana Kültür Merkezi'nde.", konser, sertab, mevlana, anadolu, 4, "21:00", 3200, 2200, 1400, "konser-sahne.jpg");
        event("Manga Adana", "Manga yaz turnesinin Adana durağında, Merkez Park'ta.", konser, manga, merkezPark, anadolu, 9, "21:30", 2600, 1800, 1100, "rock-konser.jpg");
        event("Duman Eskişehir", "Duman, Haller Gençlik Merkezi'nde öğrencilerle buluşuyor.", konser, duman, haller, demo, 13, "21:00", 3500, 2400, 1600, "rock-konser.jpg");
        event("Resul Dindar Samsun", "Resul Dindar Karadeniz ezgileriyle Atakum Açıkhava'da.", konser, resul, atakum, anadolu, 18, "21:00", 1800, 1300, 900, "konser-sahne.jpg");
        event("Cem Yılmaz Kayseri", "Cem Yılmaz gösterisiyle Kadir Has Kongre Merkezi'nde.", standup, cem, kadirHas, demo, 23, "21:00", 3800, 2500, 1400, "standup-neon.jpg");
        event("Melike Şahin Mersin", "Melike Şahin deniz kenarında bir konserle Mersin'de.", konser, melike, mersinKultur, anadolu, 30, "21:00", 2800, 1900, 1200, "konser-sahne.jpg");
        log.info("Örnek kategori, sanatçı, mekan ve etkinlikler hazır");
    }

    private Category category(String name, String imageName) {
        return categoryRepository.findFirstByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new Category(name, imageName)));
    }

    private Artist artist(String name, String bio) {
        return artistRepository.findFirstByNameIgnoreCase(name)
                .orElseGet(() -> artistRepository.save(new Artist(name, bio)));
    }

    private Venue venue(String name, String city, int rowCount, int seatsPerRow) {
        return venueRepository.findFirstByNameIgnoreCase(name)
                .orElseGet(() -> venueRepository.save(new Venue(name, city, rowCount, seatsPerRow)));
    }

    private void event(String title, String description, Category category, Artist artist, Venue venue,
                       User organizer, int daysLater, String time, int frontPrice, int middlePrice, int price,
                       String imageName) {
        boolean zoned = frontPrice != price || middlePrice != price;
        Optional<Event> existing = eventRepository.findFirstByTitleIgnoreCase(title);
        if (existing.isPresent()) {
            Event event = existing.get();
            boolean changed = false;
            if (event.getImageName() == null && imageName != null) {
                event.setImageName(imageName);
                changed = true;
            }
            if (zoned && event.getFrontPrice() == null && event.getMiddlePrice() == null) {
                event.setPrice(price);
                event.setZonePrices(frontPrice, middlePrice);
                changed = true;
            }
            if (changed) {
                eventRepository.save(event);
            }
            return;
        }
        LocalDateTime startsAt = LocalDate.now().plusDays(daysLater).atTime(LocalTime.parse(time));
        Event event = new Event(title, description, category, artist, venue, organizer, startsAt, price);
        if (zoned) {
            event.setZonePrices(frontPrice, middlePrice);
        }
        event.setImageName(imageName);
        eventRepository.save(event);
    }
}
