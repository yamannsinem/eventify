package com.eventify.unit;

import com.eventify.user.ApplicationException;
import com.eventify.user.ApplicationStatus;
import com.eventify.user.OrganizerApplication;
import com.eventify.user.OrganizerApplicationForm;
import com.eventify.user.OrganizerApplicationRepository;
import com.eventify.user.OrganizerApplicationService;
import com.eventify.user.Role;
import com.eventify.user.User;
import com.eventify.user.UserRepository;
import com.eventify.user.UserSessions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("OrganizerApplicationService birim testleri")
class OrganizerApplicationServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 2, 12, 0);
    private static final String EMAIL = "musteri@eventify.local";

    @Mock
    private OrganizerApplicationRepository applicationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserSessions userSessions;

    private OrganizerApplicationService service;
    private User customer;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        service = new OrganizerApplicationService(applicationRepository, userRepository, userSessions, clock);
        customer = new User("Deniz Kaya", EMAIL, "hash", Role.USER);
        ReflectionTestUtils.setField(customer, "id", 7L);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(customer));
        when(applicationRepository.save(any(OrganizerApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("Müşterinin başvurusu değerlendirilmek üzere bekleyen başvuru olarak kaydedilir")
    @Tag("F-21")
    void apply_savesPendingApplication() {
        OrganizerApplication application = service.apply(EMAIL, form("İstanbul", "  "));

        assertEquals(ApplicationStatus.PENDING, application.getStatus());
        assertEquals("Kıyı Organizasyon", application.getOrganizationName());
        assertEquals(NOW, application.getCreatedAt());
        assertNull(application.getWebsite());
        assertEquals(Role.USER, customer.getRole());
    }

    @Test
    @DisplayName("Bekleyen başvurusu olan müşteri ikinci kez başvuramaz, listede olmayan il kabul edilmez")
    @Tag("F-21")
    void apply_withPendingApplicationOrUnknownCity_isRejected() {
        when(applicationRepository.existsByUserIdAndStatus(7L, ApplicationStatus.PENDING)).thenReturn(true);
        ApplicationException pending = assertThrows(ApplicationException.class,
                () -> service.apply(EMAIL, form("İstanbul", null)));
        assertEquals("Değerlendirmede olan bir başvurun zaten var.", pending.getMessage());

        when(applicationRepository.existsByUserIdAndStatus(7L, ApplicationStatus.PENDING)).thenReturn(false);
        assertThrows(ApplicationException.class, () -> service.apply(EMAIL, form("Atlantis", null)));
        verify(applicationRepository, never()).save(any());
    }

    @ParameterizedTest(name = "{0} rolündeki kullanıcı başvuru yapamaz")
    @EnumSource(value = Role.class, names = {"ORGANIZER", "ADMIN"})
    @DisplayName("Organizatör ve admin hesapları organizatör başvurusu yapamaz")
    @Tag("F-21")
    void apply_byNonCustomer_isRejected(Role role) {
        customer.setRole(role);

        assertThrows(ApplicationException.class, () -> service.apply(EMAIL, form("Ankara", null)));
        verify(applicationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Onaylanan başvuruda kullanıcı organizatör olur ve açık oturumu kapatılır")
    @Tag("F-21")
    @Tag("G-07")
    void approve_makesUserOrganizer_andEndsSessions() {
        OrganizerApplication application = pending();

        service.approve(3L);

        assertEquals(Role.ORGANIZER, customer.getRole());
        assertEquals(ApplicationStatus.APPROVED, application.getStatus());
        assertEquals(NOW, application.getDecidedAt());
        verify(userRepository).save(customer);
        verify(userSessions).end(EMAIL);
    }

    @Test
    @DisplayName("Ret için en az 10 karakterlik gerekçe gerekir, sonuçlanmış başvuru yeniden karara bağlanamaz")
    @Tag("F-21")
    void reject_requiresReason_andDecidedApplicationCannotChange() {
        OrganizerApplication application = pending();

        assertThrows(ApplicationException.class, () -> service.reject(3L, "kısa"));
        assertEquals(ApplicationStatus.PENDING, application.getStatus());

        service.reject(3L, "Etkinlik bilgileri yetersiz, web sitesi ekleyip tekrar başvur.");

        assertEquals(ApplicationStatus.REJECTED, application.getStatus());
        assertEquals("Etkinlik bilgileri yetersiz, web sitesi ekleyip tekrar başvur.", application.getAdminNote());
        assertEquals(Role.USER, customer.getRole());
        assertThrows(ApplicationException.class, () -> service.approve(3L));
        verify(userSessions, never()).end(any());
    }

    private OrganizerApplication pending() {
        OrganizerApplication application = new OrganizerApplication(customer, "Kıyı Organizasyon", "05551234567",
                "İzmir", null, "Ege kıyısında açık hava konserleri düzenliyoruz.", NOW.minusDays(1));
        when(applicationRepository.findById(3L)).thenReturn(Optional.of(application));
        return application;
    }

    private static OrganizerApplicationForm form(String city, String website) {
        OrganizerApplicationForm form = new OrganizerApplicationForm();
        form.setOrganizationName(" Kıyı Organizasyon ");
        form.setPhone("0555 123 45 67");
        form.setCity(city);
        form.setWebsite(website);
        form.setDescription("Ege kıyısında yaz boyunca açık hava konserleri düzenliyoruz.");
        return form;
    }
}
