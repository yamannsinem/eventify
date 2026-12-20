package com.eventify.user;

public class SelfModificationException extends RuntimeException {

    public SelfModificationException() {
        super("Kendi hesabının rolünü değiştiremez veya hesabını kilitleyemezsin");
    }
}
