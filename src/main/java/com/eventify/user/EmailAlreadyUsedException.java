package com.eventify.user;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("Bu e-posta adresi zaten kullanılıyor: " + email);
    }
}
