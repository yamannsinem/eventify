package com.eventify.user;

public enum ApplicationStatus {
    PENDING("Değerlendiriliyor"),
    APPROVED("Onaylandı"),
    REJECTED("Reddedildi");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
