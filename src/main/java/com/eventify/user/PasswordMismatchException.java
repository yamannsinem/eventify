package com.eventify.user;

public class PasswordMismatchException extends RuntimeException {

    public PasswordMismatchException() {
        super("Şifreler eşleşmiyor");
    }
}
