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

        Artist caz = artist("Gece Yarısı Caz Orkestrası", "Klasik caz standartlarını kendi yorumlarıyla sahneye taşıyan orkestra.");
        Artist deniz = artist("Deniz Aksoy", "Akustik pop şarkılarıyla tanınan şarkıcı ve söz yazarı.");
        Artist mavi = artist("Mavi Rüzgar", "Enerjik canlı performanslarıyla bilinen alternatif rock grubu.");
        Artist ece = artist("Ece Tunalı", "Gündelik hayatın küçük tuhaflıklarını anlatan stand-up sanatçısı.");
        Artist kent = artist("Kent Tiyatrosu", "Klasik ve modern oyunları sahneleyen tiyatro topluluğu.");
        Artist nova = artist("DJ Nova", "Elektronik müzik prodüktörü ve DJ.");
        Artist senfoni = artist("Kuzey Senfoni Orkestrası", "Barok dönemden film müziklerine geniş bir repertuvarla çalan senfoni orkestrası.");
        Artist yildizBale = artist("Yıldız Balesi", "Klasik bale eserlerini genç dansçılarla sahneleyen bale topluluğu.");
        Artist griKuslar = artist("Gri Kuşlar", "Gitar ağırlıklı şarkılarıyla festivallerin aranan rock grubu.");
        Artist selin = artist("Selin Duru", "Yaz şarkılarıyla tanınan pop şarkıcısı.");
        Artist saksafon = artist("Mavi Saksafon Trio", "Saksafon, kontrbas ve davuldan oluşan caz üçlüsü.");
        Artist murat = artist("Murat Ekin", "Büyük şehir hayatını anlatan stand-up gösterileriyle tanınan komedyen.");
        Artist kahkaha = artist("Kahkaha Atölyesi", "Seyirciden gelen önerilerle sahnede doğaçlama yapan komedi topluluğu.");
        Artist kivilcim = artist("Kıvılcım Dans Topluluğu", "Modern dans ve sokak dansını birleştiren dans topluluğu.");
        Artist egeKolektif = artist("Ege Müzik Kolektifi", "Ege'nin farklı şehirlerinden müzisyenlerin oluşturduğu festival topluluğu.");
        Artist lale = artist("Lale Opera Topluluğu", "Sevilen opera eserlerini sahneleyen opera topluluğu.");
        Artist yildizlar = artist("Anadolu Yıldızları", "Gösteri maçlarıyla tanınan basketbol takımı.");
        Artist kiyi = artist("Kıyı Futbol Kulübü", "Karadeniz'in genç futbol kulübü.");
        Artist bisiklet = artist("Ege Bisiklet Kulübü", "Şehir içi ve doğa bisiklet turları düzenleyen kulüp.");
        Artist kosu = artist("Kent Koşu Kulübü", "Her seviyeden koşucunun katıldığı şehir koşuları düzenleyen kulüp.");
        Artist ring = artist("Ring Akademi", "Amatör boks müsabakaları düzenleyen spor kulübü.");
        Artist masal = artist("Masal Sahnesi", "Çocuklar ve aileler için masal uyarlamaları sahneleyen tiyatro.");

        Venue liman = venue("Liman Sahnesi", "İzmir", 10, 20);
        Venue kordon = venue("Kordon Açıkhava", "İzmir", 12, 26);
        Venue gar = venue("Gar Sahnesi", "Ankara", 8, 16);
        Venue baskent = venue("Başkent Konser Salonu", "Ankara", 12, 24);
        Venue ankaraSpor = venue("Ankara Spor Salonu", "Ankara", 14, 28);
        Venue moda = venue("Moda Kulüp", "İstanbul", 6, 12);
        Venue bogaz = venue("Boğaz Açıkhava", "İstanbul", 12, 24);
        Venue atolye = venue("Atölye Sahne", "İstanbul", 6, 10);
        Venue opera = venue("Kent Operası", "İstanbul", 14, 26);
        Venue arena = venue("Kuzey Arena", "İstanbul", 16, 30);
        Venue kadikoy = venue("Kadıköy Sahne", "İstanbul", 8, 16);
        Venue fuar = venue("Fuar Alanı", "Bursa", 12, 24);
        Venue uludag = venue("Uludağ Kültür Merkezi", "Bursa", 10, 18);
        Venue kaleici = venue("Kaleiçi Açıkhava", "Antalya", 12, 24);
        Venue porsuk = venue("Porsuk Sahnesi", "Eskişehir", 8, 14);
        Venue karadeniz = venue("Karadeniz Arena", "Trabzon", 12, 24);
        Venue kale = venue("Kale Sahnesi", "Gaziantep", 8, 16);

        event("Gece Yarısı Caz", "Şehrin en sıcak caz gecesi. Standartlar, doğaçlamalar ve sürprizlerle dolu iki saatlik bir konser.", konser, caz, liman, demo, 2, "21:00", 450, "caz-trompet.jpg");
        event("Hamlet", "Shakespeare'in ölümsüz eseri, Kent Tiyatrosu'nun yeni yorumuyla. Oyun bir ara ile yaklaşık 2,5 saat sürer.", tiyatro, kent, gar, demo, 4, "20:30", 320, null);
        event("Kahkaha Gecesi", "Ece Tunalı'dan tamamen yeni hikayeler. 16 yaş ve üzeri için uygundur.", standup, ece, moda, demo, 5, "21:30", 380, "standup-neon.jpg");
        event("Sihirli Orman", "Çocuklar ve aileler için müzikli bir masal oyunu. Giriş ücretsizdir, koltuk ayırmak yeterli.", aile, kent, atolye, demo, 6, "14:00", 0, null);
        event("Kış Festivali", "Gün boyu müzik, yemek alanları ve sürpriz konuklar. Akşam DJ Nova sahnede.", festival, nova, fuar, demo, 9, "18:00", 600, null);
        event("Deniz Aksoy Akustik", "Sevilen şarkılar sade ve akustik düzenlemelerle. Boğaz manzarası eşliğinde bir akşam.", konser, deniz, bogaz, demo, 12, "21:00", 550, "akustik-gitar.jpg");
        event("Mavi Rüzgar Turne Finali", "Grubun yılın son büyük konseri. Yeni albümden şarkılar ilk kez canlı çalınacak.", konser, mavi, gar, demo, 16, "21:00", 500, "rock-konser.jpg");
        event("Martı", "Çehov'un klasiği küçük sahnede, seyirciye çok yakın bir deneyim.", tiyatro, kent, atolye, demo, 20, "20:00", 280, "tiyatro-salon.jpg");
        event("Ece Tunalı Açıkhavada", "Yılın en büyük stand-up gecesi açık havada.", standup, ece, bogaz, demo, 25, "21:00", 420, "standup-sahne.jpg");
        event("Elektronik Gece", "Sabaha kadar elektronik müzik, ışık ve görsel şov.", festival, nova, moda, demo, 30, "23:00", 350, "elektronik-kulup.jpg");
        event("Caz Brunch", "Pazar öğlesi hafif caz eşliğinde kahvaltı keyfi.", konser, caz, atolye, demo, 38, "12:00", 300, "caz-saksafon.jpg");
        event("Deniz Aksoy İzmir", "Akustik turnenin İzmir durağı.", konser, deniz, liman, demo, 45, "21:00", 480, null);

        event("Murat Ekin: Bir Garip İstanbul", "Trafik, kira ve komşular. Büyük şehirde hayatta kalmanın komik hali.", standup, murat, kadikoy, demo, 0, "22:00", 350, "standup-sahne.jpg");
        event("Saksafon ve Şehir", "Mavi Saksafon Trio'dan şehir şarkılarının caz yorumları.", konser, saksafon, kadikoy, demo, 1, "21:00", 300, "caz-saksafon.jpg");
        event("DJ Nova Kulüp Gecesi", "Kuzey Arena'nın küçük salonunda gece yarısından sonra başlayan elektronik müzik gecesi.", konser, nova, arena, demo, 1, "23:30", 400, "dj-gecesi.jpg");
        event("Basketbol: Anadolu Yıldızları Gösteri Maçı", "Smaç yarışması, üçlük atışları ve devre arasında sürpriz gösteriler.", spor, yildizlar, ankaraSpor, anadolu, 2, "19:00", 180, "spor-basketbol.jpg");
        event("Gri Kuşlar Konseri", "Gri Kuşlar yeni albümüyle İstanbul'da. Konfeti ve ışık şovu eşliğinde.", konser, griKuslar, arena, demo, 3, "21:00", 550, "konser-konfeti.jpg");
        event("Masal Sahnesi: Pinokyo", "Yalan söyledikçe burnu uzayan Pinokyo'nun maceraları, şarkılarla.", aile, masal, uludag, demo, 3, "14:00", 120, "tiyatro-salon.jpg");
        event("Kıyı FK Gösteri Maçı", "Kıyı Futbol Kulübü'nün taraftarlarla buluştuğu gösteri maçı. Giriş ücretsizdir.", spor, kiyi, karadeniz, anadolu, 5, "14:00", 0, "spor-futbol.jpg");
        event("Kahkaha Atölyesi Doğaçlama", "Senaryo yok, her şey sizin önerilerinizle sahnede doğuyor.", standup, kahkaha, porsuk, anadolu, 6, "21:00", 220, "standup-neon.jpg");
        event("Yeni Yıl Senfonisi", "Strauss valsleri ve film müzikleriyle yeni yıla merhaba.", klasik, senfoni, opera, demo, 7, "20:00", 650, "klasik-orkestra.jpg");
        event("Selin Duru Yaz Şarkıları", "Kışın ortasında bir yaz konseri. Sevilen şarkılar yeni düzenlemeleriyle.", konser, selin, kordon, demo, 8, "21:00", 480, "konser-sahne.jpg");
        event("Kıvılcım: Modern Dans", "Modern dans ile sokak dansının buluştuğu enerjik bir gösteri.", dans, kivilcim, kadikoy, demo, 9, "20:00", 280, "dans.jpg");
        event("Kuğu Gölü", "Çaykovski'nin ünlü balesi, Yıldız Balesi'nin genç dansçılarıyla.", dans, yildizBale, opera, demo, 10, "20:00", 700, "bale.jpg");
        event("Masal Sahnesi: Keloğlan", "Keloğlan'ın akıl dolu maceraları. Çocuklar için ücretsiz gösteri.", aile, masal, kale, anadolu, 10, "13:00", 0, null);
        event("Gri Kuşlar Ankara", "Turnenin Ankara durağı, yeni şarkılar ve sevilen klasikler.", konser, griKuslar, baskent, anadolu, 11, "21:00", 500, "rock-konser.jpg");
        event("Ege Bisiklet Turu", "Kordon boyunca 25 km'lik keyifli bir sürüş. Katılım ücretsizdir, kask zorunludur.", spor, bisiklet, kordon, demo, 12, "09:00", 0, "spor-bisiklet.jpg");
        event("Eskişehir Caz Gecesi", "Porsuk kenarında samimi bir caz akşamı.", konser, saksafon, porsuk, anadolu, 13, "20:30", 260, "caz-trompet.jpg");
        event("Carmen", "Bizet'nin tutku dolu operası, Lale Opera Topluluğu yorumuyla.", klasik, lale, baskent, demo, 14, "20:00", 600, "opera.jpg");
        event("Selin Duru Antalya", "Kaleiçi'nde yıldızların altında bir konser.", konser, selin, kaleici, anadolu, 15, "21:30", 450, "konser-sahne.jpg");
        event("All-Star Basketbol Gecesi", "Ligin yıldız oyuncuları aynı sahada. Smaç ve üçlük yarışmaları dahil.", spor, yildizlar, arena, demo, 17, "20:00", 300, "spor-arena.jpg");
        event("Barok Akşamları", "Bach ve Vivaldi'nin sevilen eserleri oda orkestrası düzeninde.", klasik, senfoni, uludag, demo, 18, "19:30", 400, "klasik-orkestra.jpg");
        event("Murat Ekin Ankara", "Bir Garip İstanbul gösterisinin Ankara uyarlaması.", standup, murat, gar, demo, 19, "21:00", 330, "standup-sahne.jpg");
        event("Ege Müzik Festivali", "İki sahnede 12 grup, gün batımına kadar süren konserler.", festival, egeKolektif, kordon, demo, 21, "16:00", 750, "festival-gunbatimi.jpg");
        event("Kent Koşusu 10K", "Kaleiçi'nden başlayan 10 km'lik şehir koşusu. Her katılımcıya madalya verilir.", spor, kosu, kaleici, anadolu, 22, "08:30", 150, "spor-kosu.jpg");
        event("Kuğu Gölü Ankara", "Yıldız Balesi'nin Kuğu Gölü yorumu bu kez Ankara'da.", dans, yildizBale, baskent, anadolu, 24, "20:00", 650, "bale.jpg");
        event("Karadeniz Yayla Festivali", "Kemençe, horon ve yöresel lezzetlerle dolu bir gün.", festival, egeKolektif, karadeniz, anadolu, 26, "15:00", 350, null);
        event("Akustik Akşam: Deniz Aksoy", "Gaziantep'te sade ve samimi bir akustik konser.", konser, deniz, kale, anadolu, 27, "21:00", 380, "akustik-gitar.jpg");
        event("Ring Gecesi: Boks Şampiyonası", "Amatör boks şampiyonasının final maçları.", spor, ring, ankaraSpor, demo, 28, "20:00", 250, "spor-boks.jpg");
        event("Opera Gala", "Ünlü operalardan en sevilen aryalar tek gecede.", klasik, lale, opera, demo, 31, "20:00", 800, "opera.jpg");
        event("Mavi Rüzgar Bursa", "Mavi Rüzgar ilk kez Bursa'da.", konser, mavi, uludag, demo, 33, "21:00", 420, "konser-konfeti.jpg");
        event("Trabzon Rock Gecesi", "Gri Kuşlar ve konuk gruplarla Karadeniz'de rock gecesi.", konser, griKuslar, karadeniz, anadolu, 35, "21:00", 400, "konser-sahne.jpg");
        event("Ece Tunalı Antalya", "Ece Tunalı'nın yeni gösterisi Antalya'da.", standup, ece, kaleici, anadolu, 40, "21:00", 390, "standup-neon.jpg");

        event("Sonbahar Caz Akşamı", "Gece Yarısı Caz Orkestrası'ndan sonbahar şarkıları ve sevilen standartlar.", konser, caz, liman, demo, -12, "21:00", 400, "caz-trompet.jpg");
        event("Ece Tunalı: İlk Gösteri", "Ece Tunalı'nın ilk solo gösterisi, küçük salonda samimi bir gece.", standup, ece, moda, demo, -4, "21:00", 300, "standup-sahne.jpg");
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
                       User organizer, int daysLater, String time, int price, String imageName) {
        Optional<Event> existing = eventRepository.findFirstByTitleIgnoreCase(title);
        if (existing.isPresent()) {
            Event event = existing.get();
            if (event.getImageName() == null && imageName != null) {
                event.setImageName(imageName);
                eventRepository.save(event);
            }
            return;
        }
        LocalDateTime startsAt = LocalDate.now().plusDays(daysLater).atTime(LocalTime.parse(time));
        Event event = new Event(title, description, category, artist, venue, organizer, startsAt, price);
        event.setImageName(imageName);
        eventRepository.save(event);
    }
}
