package com.eventify.unit;

import com.eventify.user.LoginAttempts;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptsTest {

    private static final String EMAIL = "ayse@mail.com";

    private final MovableClock clock = new MovableClock(Instant.parse("2026-12-22T09:00:00Z"));
    private final LoginAttempts loginAttempts = new LoginAttempts(clock);

    @Test
    @DisplayName("Beşinci hatalı denemeden sonra e-posta engellenir, büyük küçük harf ve boşluk fark etmez")
    @Tag("G-06")
    void fifthFailure_blocksEmail() {
        for (int attempt = 1; attempt <= 4; attempt++) {
            loginAttempts.failed(EMAIL);
        }
        assertFalse(loginAttempts.isBlocked(EMAIL));

        loginAttempts.failed(" AYSE@mail.com ");

        assertTrue(loginAttempts.isBlocked(EMAIL));
        assertFalse(loginAttempts.isBlocked("baska@mail.com"));
    }

    @Test
    @DisplayName("Engel 15 dakika sonra kalkar, başarılı giriş hatalı deneme sayısını sıfırlar")
    @Tag("G-06")
    void block_endsAfterFifteenMinutes_andSuccessResets() {
        for (int attempt = 1; attempt <= 5; attempt++) {
            loginAttempts.failed(EMAIL);
        }
        clock.forward(Duration.ofMinutes(14));
        assertTrue(loginAttempts.isBlocked(EMAIL));

        clock.forward(Duration.ofMinutes(1));
        assertFalse(loginAttempts.isBlocked(EMAIL));

        for (int attempt = 1; attempt <= 4; attempt++) {
            loginAttempts.failed(EMAIL);
        }
        loginAttempts.succeeded(EMAIL);
        loginAttempts.failed(EMAIL);
        assertFalse(loginAttempts.isBlocked(EMAIL));
    }

    private static final class MovableClock extends Clock {

        private Instant now;

        private MovableClock(Instant start) {
            this.now = start;
        }

        private void forward(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("Europe/Istanbul");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
