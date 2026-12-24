package com.eventify.audit;

public enum AuditAction {
    ROLE_CHANGED("Rol değiştirildi"),
    USER_LOCKED("Hesap kilitlendi"),
    USER_UNLOCKED("Hesap kilidi açıldı"),
    CATEGORY_CREATED("Kategori eklendi"),
    CATEGORY_DELETED("Kategori silindi"),
    EVENT_DELETED("Etkinlik silindi"),
    COUPON_CREATED("Kupon oluşturuldu"),
    COUPON_ACTIVATED("Kupon açıldı"),
    COUPON_DEACTIVATED("Kupon kapatıldı"),
    REVIEW_DELETED("Yorum silindi");

    private final String label;

    AuditAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
