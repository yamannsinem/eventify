package com.eventify.order;

public enum PaymentMethod {
    CARD("Kart"),
    FREE("Ücretsiz");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
