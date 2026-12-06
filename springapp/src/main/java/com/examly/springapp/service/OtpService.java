package com.examly.springapp.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Service;

@Service
public class OtpService {

    private static final Duration OTP_TTL = Duration.ofMinutes(5);
    private static final Duration VERIFIED_TTL = Duration.ofMinutes(10);
    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(30);
    private static final int MAX_ATTEMPTS = 5;

    private static class OtpEntry {
        final String code;
        final Instant createdAt = Instant.now();
        final Instant expiresAt;
        int attempts = 0;

        OtpEntry(String code) {
            this.code = code;
            this.expiresAt = createdAt.plus(OTP_TTL);
        }
    }

    private final SecureRandom random = new SecureRandom();
    private final ConcurrentMap<String, OtpEntry> otps = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Instant> verified = new ConcurrentHashMap<>();

    private String key(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    /** Returns a new OTP, or null if one was requested too recently. */
    public String issue(String email) {
        String k = key(email);
        OtpEntry existing = otps.get(k);
        if (existing != null && Instant.now().isBefore(existing.createdAt.plus(RESEND_COOLDOWN))) {
            return null;
        }
        String code = String.valueOf(100000 + random.nextInt(900000));
        otps.put(k, new OtpEntry(code));
        verified.remove(k);
        return code;
    }

    public synchronized boolean verify(String email, String otp) {
        String k = key(email);
        OtpEntry entry = otps.get(k);
        if (entry == null || otp == null) {
            return false;
        }
        if (Instant.now().isAfter(entry.expiresAt) || entry.attempts >= MAX_ATTEMPTS) {
            otps.remove(k);
            return false;
        }
        entry.attempts++;
        if (entry.code.equals(otp.trim())) {
            otps.remove(k);
            verified.put(k, Instant.now().plus(VERIFIED_TTL));
            return true;
        }
        return false;
    }

    /** True once after a successful verification, then the permission is used up. */
    public boolean consumeVerified(String email) {
        Instant until = verified.remove(key(email));
        return until != null && Instant.now().isBefore(until);
    }
}