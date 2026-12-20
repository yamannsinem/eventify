package com.eventify.user;

public class InvalidCurrentPasswordException extends RuntimeException {

    public InvalidCurrentPasswordException() {
        super("Mevcut şifre hatalı");
    }
}
