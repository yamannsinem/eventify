package com.eventify.config;

import com.eventify.event.Artist;
import com.eventify.event.ArtistRepository;
import com.eventify.event.Category;
import com.eventify.event.CategoryRepository;
import com.eventify.event.Event;
import com.eventify.event.EventRepository;
import com.eventify.event.Venue;
import com.eventify.event.VenueRepository;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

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

    public DemoCatalogInitializer(CategoryRepository categoryRepository, ArtistRepository artistRepository,
                                  VenueRepository venueRepository, EventRepository eventRepository,
                                  UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.artistRepository = artistRepository;
        this.venueRepository = venueRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }
        Optional<User> organizer = userRepository.findByEmailIgnoreCase("organizer@eventify.local");
        if (organizer.isEmpty()) {
            log.warn("Demo organizatör olmadığı için örnek etkinlikler oluşturulmadı");
            return;
        }

        Category konser = categoryRepository.save(new Category("Konser", "kategori-konser.jpg"));
        Category tiyatro = categoryRepository.save(new Category("Tiyatro", "kategori-tiyatro.jpg"));
        Category standup = categoryRepository.save(new Category("Stand-up", "kategori-standup.jpg"));
        Category festival = categoryRepository.save(new Category("Festival", "kategori-festival.jpg"));
        Category aile = categoryRepository.save(new Category("Aile", "panel-isiklar.jpg"));
        categoryRepository.save(new Category("Spor", "giris-sahne.jpg"));

        Artist caz = artistRepository.save(new Artist("Gece Yarısı Caz Orkestrası", "Klasik caz standartlarını kendi yorumlarıyla sahneye taşıyan orkestra."));
        Artist deniz = artistRepository.save(new Artist("Deniz Aksoy", "Akustik pop şarkılarıyla tanınan şarkıcı ve söz yazarı."));
        Artist mavi = artistRepository.save(new Artist("Mavi Rüzgar", "Enerjik canlı performanslarıyla bilinen alternatif rock grubu."));
        Artist ece = artistRepository.save(new Artist("Ece Tunalı", "Gündelik hayatın küçük tuhaflıklarını anlatan stand-up sanatçısı."));
        Artist kent = artistRepository.save(new Artist("Kent Tiyatrosu", "Klasik ve modern oyunları sahneleyen tiyatro topluluğu."));
        Artist nova = artistRepository.save(new Artist("DJ Nova", "Elektronik müzik prodüktörü ve DJ."));

        Venue liman = venueRepository.save(new Venue("Liman Sahnesi", "İzmir", 10, 20));
        Venue gar = venueRepository.save(new Venue("Gar Sahnesi", "Ankara", 8, 16));
        Venue moda = venueRepository.save(new Venue("Moda Kulüp", "İstanbul", 6, 12));
        Venue fuar = venueRepository.save(new Venue("Fuar Alanı", "Bursa", 12, 24));
        Venue bogaz = venueRepository.save(new Venue("Boğaz Açıkhava", "İstanbul", 12, 24));
        Venue atolye = venueRepository.save(new Venue("Atölye Sahne", "İstanbul", 6, 10));

        User owner = organizer.get();
        save("Gece Yarısı Caz", "Şehrin en sıcak caz gecesi. Standartlar, doğaçlamalar ve sürprizler.", konser, caz, liman, owner, 2, "21:00", 450);
        save("Hamlet", "Shakespeare'in ölümsüz eseri, Kent Tiyatrosu'nun yeni yorumuyla.", tiyatro, kent, gar, owner, 4, "20:30", 320);
        save("Kahkaha Gecesi", "Ece Tunalı'dan tamamen yeni hikayeler.", standup, ece, moda, owner, 5, "21:30", 380);
        save("Sihirli Orman", "Çocuklar ve aileler için müzikli bir masal oyunu. Giriş ücretsiz.", aile, kent, atolye, owner, 6, "14:00", 0);
        save("Kış Festivali", "Gün boyu müzik, yemek ve sürpriz konuklar.", festival, nova, fuar, owner, 9, "18:00", 600);
        save("Deniz Aksoy Akustik", "Sevilen şarkılar, sade ve akustik düzenlemelerle.", konser, deniz, bogaz, owner, 12, "21:00", 550);
        save("Mavi Rüzgar Turne Finali", "Grubun yılın son büyük konseri.", konser, mavi, gar, owner, 16, "21:00", 500);
        save("Martı", "Çehov'un klasiği küçük sahnede, yakın bir deneyim.", tiyatro, kent, atolye, owner, 20, "20:00", 280);
        save("Ece Tunalı Açıkhavada", "Yılın en büyük stand-up gecesi açık havada.", standup, ece, bogaz, owner, 25, "21:00", 420);
        save("Elektronik Gece", "Sabaha kadar elektronik müzik.", festival, nova, moda, owner, 30, "23:00", 350);
        save("Caz Brunch", "Pazar öğlesi hafif caz eşliğinde.", konser, caz, atolye, owner, 38, "12:00", 300);
        save("Deniz Aksoy İzmir", "Akustik turnenin İzmir durağı.", konser, deniz, liman, owner, 45, "21:00", 480);
        log.info("Örnek kategori, sanatçı, mekan ve etkinlikler oluşturuldu");
    }

    private void save(String title, String description, Category category, Artist artist, Venue venue,
                      User organizer, int daysLater, String time, int price) {
        LocalDateTime startsAt = LocalDate.now().plusDays(daysLater).atTime(LocalTime.parse(time));
        eventRepository.save(new Event(title, description, category, artist, venue, organizer, startsAt, price));
    }
}
