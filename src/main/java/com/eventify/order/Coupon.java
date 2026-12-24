package com.eventify.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "discount_percent", nullable = false)
    private int discountPercent;

    @Column(name = "max_uses", nullable = false)
    private int maxUses;

    @Column(name = "used_count", nullable = false)
    private int usedCount;

    @Column(name = "valid_until", nullable = false)
    private LocalDate validUntil;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Coupon() {
    }

    public Coupon(String code, int discountPercent, int maxUses, LocalDate validUntil, LocalDateTime createdAt) {
        this.code = code;
        this.discountPercent = discountPercent;
        this.maxUses = maxUses;
        this.validUntil = validUntil;
        this.createdAt = createdAt;
    }

    public boolean isExpired(LocalDate today) {
        return today.isAfter(validUntil);
    }

    public boolean isUsedUp() {
        return usedCount >= maxUses;
    }

    public void use() {
        usedCount++;
    }

    public String statusLabel(LocalDate today) {
        if (!active) {
            return "Kapalı";
        }
        if (isExpired(today)) {
            return "Süresi doldu";
        }
        if (isUsedUp()) {
            return "Tükendi";
        }
        return "Geçerli";
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public int getMaxUses() {
        return maxUses;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
