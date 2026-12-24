package com.eventify.order;

public enum PaymentStatus {
    COMPLETED("Ödendi"),
    PARTIALLY_REFUNDED("Kısmi iade"),
    REFUNDED("İade edildi");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
