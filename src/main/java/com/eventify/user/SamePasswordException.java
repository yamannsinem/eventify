package com.eventify.user;

public class SamePasswordException extends RuntimeException {

    public SamePasswordException() {
        super("Yeni şifre eskisiyle aynı olamaz");
    }
}
