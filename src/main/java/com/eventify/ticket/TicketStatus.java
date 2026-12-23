package com.eventify.ticket;

public enum TicketStatus {
    HELD("Ödeme bekleniyor"),
    PAID("Aktif"),
    CANCELLED("İptal edildi");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
