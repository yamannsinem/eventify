package com.eventify.order;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class CouponForm {

    @NotNull(message = "Kupon kodu 4-20 harf veya rakamdan oluşmalı")
    @Pattern(regexp = "[A-Za-z0-9]{4,20}", message = "Kupon kodu 4-20 harf veya rakamdan oluşmalı")
    private String code;

    @NotNull(message = "İndirim oranı %1 ile %90 arasında olmalı")
    @Min(value = 1, message = "İndirim oranı %1 ile %90 arasında olmalı")
    @Max(value = 90, message = "İndirim oranı %1 ile %90 arasında olmalı")
    private Integer discountPercent;

    @NotNull(message = "Kullanım hakkı 1 ile 1000 arasında olmalı")
    @Min(value = 1, message = "Kullanım hakkı 1 ile 1000 arasında olmalı")
    @Max(value = 1000, message = "Kullanım hakkı 1 ile 1000 arasında olmalı")
    private Integer maxUses;

    @NotNull(message = "Son geçerlilik tarihini seçin")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validUntil;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(Integer discountPercent) {
        this.discountPercent = discountPercent;
    }

    public Integer getMaxUses() {
        return maxUses;
    }

    public void setMaxUses(Integer maxUses) {
        this.maxUses = maxUses;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }
}
