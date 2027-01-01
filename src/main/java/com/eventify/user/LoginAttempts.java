package com.eventify.user;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginAttempts {

    public static final int MAX_FAILURES = 5;
    public static final Duration BLOCK_TIME = Duration.ofMinutes(15);

    private record Attempt(int failures, LocalDateTime lastFailure) {
    }

    private final Clock clock;
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    public void failed(String email) {
        String key = key(email);
        if (key.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        attempts.compute(key, (ignored, old) -> old == null || expired(old, now)
                ? new Attempt(1, now)
                : new Attempt(old.failures() + 1, now));
    }

    public void succeeded(String email) {
        attempts.remove(key(email));
    }

    public boolean isBlocked(String email) {
        String key = key(email);
        Attempt attempt = attempts.get(key);
        if (attempt == null) {
            return false;
        }
        if (expired(attempt, LocalDateTime.now(clock))) {
            attempts.remove(key);
            return false;
        }
        return attempt.failures() >= MAX_FAILURES;
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        failed(event.getAuthentication().getName());
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        succeeded(event.getAuthentication().getName());
    }

    private static boolean expired(Attempt attempt, LocalDateTime now) {
        return !attempt.lastFailure().plus(BLOCK_TIME).isAfter(now);
    }

    private static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
