package com.eventify.user;

public enum Role {
    ADMIN("Admin"),
    ORGANIZER("Organizatör"),
    USER("Müşteri");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
