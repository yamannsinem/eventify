package com.eventify.unit;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import com.eventify.order.Coupon;
import com.eventify.order.CouponException;
import com.eventify.order.CouponForm;
import com.eventify.order.CouponRepository;
import com.eventify.order.CouponService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CouponService birim testleri")
class CouponServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 22, 12, 0);
    private static final LocalDate TODAY = NOW.toLocalDate();
    private static final String ADMIN = "admin@eventify.local";

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private AuditService auditService;

    private CouponService couponService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ISTANBUL).toInstant(), ISTANBUL);
        couponService = new CouponService(couponRepository, auditService, clock);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    @DisplayName("Kupon kodu büyük harfe çevrilerek kaydedilir ve işlem kaydına yazılır")
    @Tag("F-21")
    @Tag("F-25")
    void create_normalizesCodeAndRecordsAudit() {
        Coupon coupon = couponService.create(form(" kis25 ", TODAY.plusDays(10)), ADMIN);

        assertEquals("KIS25", coupon.getCode());
        assertEquals(0, coupon.getUsedCount());
        verify(auditService).record(ADMIN, AuditAction.COUPON_CREATED, "KIS25 · %25 · 50 kullanım");
    }

    @Test
    @DisplayName("Aynı kupon kodu ikinci kez oluşturulamaz")
    @Tag("F-21")
    void create_duplicateCode_isRejected() {
        when(couponRepository.existsByCode("KIS25")).thenReturn(true);

        CouponException error = assertThrows(CouponException.class,
                () -> couponService.create(form("kis25", TODAY.plusDays(10)), ADMIN));

        assertEquals("code", error.getField());
        verify(couponRepository, never()).save(any());
    }

    @Test
    @DisplayName("Son geçerlilik tarihi geçmiş bir gün olamaz, bugün olabilir")
    @Tag("F-21")
    void create_pastDate_isRejected() {
        CouponException error = assertThrows(CouponException.class,
                () -> couponService.create(form("ESKI", TODAY.minusDays(1)), ADMIN));
        assertEquals("validUntil", error.getField());

        assertEquals(TODAY, couponService.create(form("BUGUN", TODAY), ADMIN).getValidUntil());
    }

    @ParameterizedTest(name = "{0} kupon reddedilir: {1}")
    @CsvSource({
            "kapalı, Bu kupon artık kullanılamıyor.",
            "süresi dolmuş, Kuponun süresi dolmuş.",
            "tükenmiş, Kuponun kullanım hakkı dolmuş.",
            "ücretsiz sipariş, Ücretsiz siparişte kupon kullanılamaz."
    })
    @DisplayName("Kullanılamayan kupon doğru mesajla reddedilir")
    @Tag("F-22")
    void findUsable_rejectsUnusableCoupon(String state, String message) {
        Coupon coupon = new Coupon("KIS25", 25, 1, state.equals("süresi dolmuş") ? TODAY.minusDays(1) : TODAY, NOW);
        if (state.equals("kapalı")) {
            coupon.setActive(false);
        }
        if (state.equals("tükenmiş")) {
            coupon.use();
        }
        when(couponRepository.findByCode("KIS25")).thenReturn(Optional.of(coupon));
        int subtotal = state.equals("ücretsiz sipariş") ? 0 : 600;

        CouponException error = assertThrows(CouponException.class, () -> couponService.findUsable("kis25", subtotal));

        assertEquals(message, error.getMessage());
    }

    @Test
    @DisplayName("Olmayan kupon kodu reddedilir, boş kod kupon kullanılmadı sayılır")
    @Tag("F-22")
    void findUsable_unknownOrBlankCode() {
        when(couponRepository.findByCode("YOK")).thenReturn(Optional.empty());

        assertThrows(CouponException.class, () -> couponService.findUsable("yok", 600));
        assertNull(couponService.findUsable("  ", 600));
        assertNull(couponService.findUsable(null, 600));
    }

    @Test
    @DisplayName("Kupon son geçerlilik günü boyunca kullanılabilir")
    @Tag("F-22")
    void findUsable_onLastDay_isAccepted() {
        Coupon coupon = new Coupon("KIS25", 25, 5, TODAY, NOW);
        when(couponRepository.findByCode("KIS25")).thenReturn(Optional.of(coupon));

        assertSame(coupon, couponService.findUsable(" Kis25 ", 600));
    }

    @Test
    @DisplayName("Admin kuponu kapatınca kupon pasif olur ve işlem kaydına yazılır")
    @Tag("F-21")
    @Tag("F-25")
    void setActive_false_deactivatesAndRecordsAudit() {
        Coupon coupon = new Coupon("KIS25", 25, 5, TODAY.plusDays(5), NOW);
        when(couponRepository.findById(7L)).thenReturn(Optional.of(coupon));

        couponService.setActive(7L, false, ADMIN);

        assertFalse(coupon.isActive());
        assertEquals("Kapalı", coupon.statusLabel(TODAY));
        verify(auditService).record(ADMIN, AuditAction.COUPON_DEACTIVATED, "KIS25");
    }

    private static CouponForm form(String code, LocalDate validUntil) {
        CouponForm form = new CouponForm();
        form.setCode(code);
        form.setDiscountPercent(25);
        form.setMaxUses(50);
        form.setValidUntil(validUntil);
        return form;
    }
}
