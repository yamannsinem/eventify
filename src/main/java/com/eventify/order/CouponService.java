package com.eventify.order;

import com.eventify.audit.AuditAction;
import com.eventify.audit.AuditService;
import com.eventify.event.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class CouponService {

    private final CouponRepository couponRepository;
    private final AuditService auditService;
    private final Clock clock;

    public CouponService(CouponRepository couponRepository, AuditService auditService, Clock clock) {
        this.couponRepository = couponRepository;
        this.auditService = auditService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Coupon> findAll() {
        return couponRepository.findAllByOrderByCreatedAtDescIdDesc();
    }

    @Transactional
    public Coupon create(CouponForm form, String adminEmail) {
        String code = normalize(form.getCode());
        if (couponRepository.existsByCode(code)) {
            throw new CouponException("code", "Bu kupon kodu zaten var");
        }
        if (form.getValidUntil().isBefore(today())) {
            throw new CouponException("validUntil", "Son geçerlilik tarihi bugünden önce olamaz");
        }
        Coupon coupon = couponRepository.save(new Coupon(code, form.getDiscountPercent(), form.getMaxUses(),
                form.getValidUntil(), LocalDateTime.now(clock)));
        auditService.record(adminEmail, AuditAction.COUPON_CREATED,
                code + " · %" + coupon.getDiscountPercent() + " · " + coupon.getMaxUses() + " kullanım");
        return coupon;
    }

    @Transactional
    public Coupon setActive(Long id, boolean active, String adminEmail) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Kupon bulunamadı"));
        coupon.setActive(active);
        auditService.record(adminEmail, active ? AuditAction.COUPON_ACTIVATED : AuditAction.COUPON_DEACTIVATED,
                coupon.getCode());
        return couponRepository.save(coupon);
    }

    @Transactional
    public Coupon findUsable(String code, int subtotal) {
        if (code == null || code.isBlank()) {
            return null;
        }
        Coupon coupon = couponRepository.findByCode(normalize(code))
                .orElseThrow(() -> new CouponException("Kupon kodu geçersiz."));
        if (!coupon.isActive()) {
            throw new CouponException("Bu kupon artık kullanılamıyor.");
        }
        if (coupon.isExpired(today())) {
            throw new CouponException("Kuponun süresi dolmuş.");
        }
        if (coupon.isUsedUp()) {
            throw new CouponException("Kuponun kullanım hakkı dolmuş.");
        }
        if (subtotal == 0) {
            throw new CouponException("Ücretsiz siparişte kupon kullanılamaz.");
        }
        return coupon;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    private static String normalize(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}
