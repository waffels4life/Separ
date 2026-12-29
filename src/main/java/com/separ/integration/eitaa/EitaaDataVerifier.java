package com.separ.integration.eitaa;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class EitaaDataVerifier {

    private static final String ALGORITHM = "HmacSHA256";
    private static final Duration CLOCK_SKEW = Duration.ofMinutes(1);

    private final byte[] secretKey;
    private final Duration maxAge;
    private final Clock clock;

    public EitaaDataVerifier(String appToken, Duration maxAge, Clock clock) {
        if (appToken == null || appToken.isBlank()) {
            throw new IllegalArgumentException("Eitaa app token must not be blank.");
        }
        if (maxAge == null || maxAge.isNegative() || maxAge.isZero()) {
            throw new IllegalArgumentException("Maximum init data age must be positive.");
        }

        this.maxAge = maxAge;
        this.clock = Objects.requireNonNull(clock, "clock must not be null.");
        this.secretKey = hmac(
                "WebAppData".getBytes(StandardCharsets.UTF_8),
                appToken
        );
    }

    public Map<String, String> verify(String rawData) {
        Map<String, String> fields = parse(rawData);
        String receivedHash = fields.remove("hash");

        if (receivedHash == null || !receivedHash.matches("[0-9a-fA-F]{64}")) {
            throw new InvalidDataException("A valid hash is required.");
        }

        String checkString = fields.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(java.util.stream.Collectors.joining("\n"));

        String expectedHash = java.util.HexFormat.of().formatHex(hmac(secretKey, checkString));

        if (!MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.US_ASCII),
                receivedHash.toLowerCase(java.util.Locale.ROOT).getBytes(StandardCharsets.US_ASCII)
        )) {
            throw new InvalidDataException("Eitaa data signature is invalid.");
        }

        verifyAge(fields.get("auth_date"));
        return Collections.unmodifiableMap(fields);
    }

    private void verifyAge(String authDate) {
        if (authDate == null) {
            throw new InvalidDataException("Eitaa auth_date is missing.");
        }

        final long epochSeconds;
        try {
            epochSeconds = Long.parseLong(authDate);
        } catch (NumberFormatException exception) {
            throw new InvalidDataException("Eitaa auth_date is invalid.");
        }

        final Instant authenticatedAt;
        try {
            authenticatedAt = Instant.ofEpochSecond(epochSeconds);
        } catch (RuntimeException exception) {
            throw new InvalidDataException("Eitaa auth_date is invalid.");
        }

        Duration age = Duration.between(authenticatedAt, clock.instant());
        if (age.compareTo(maxAge) > 0 || age.compareTo(CLOCK_SKEW.negated()) < 0) {
            throw new InvalidDataException("Eitaa authentication data has expired.");
        }
    }

    private static Map<String, String> parse(String rawData) {
        if (rawData == null || rawData.isBlank()) {
            throw new InvalidDataException("Eitaa init data is empty.");
        }

        Map<String, String> fields = new TreeMap<>();
        for (String pair : rawData.split("&", -1)) {
            int separator = pair.indexOf('=');
            if (separator <= 0) {
                throw new InvalidDataException("Eitaa init data contains a malformed field.");
            }

            String key = decode(pair.substring(0, separator));
            String value = decode(pair.substring(separator + 1));
            if (key.isBlank() || fields.containsKey(key)) {
                throw new InvalidDataException("Eitaa init data contains a duplicate or empty key.");
            }
            fields.put(key, value);
        }

        return fields;
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException exception) {
            throw new InvalidDataException("Eitaa init data has invalid URL encoding.");
        }
    }

    private static byte[] hmac(byte[] key, String message) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(key, ALGORITHM));
            return mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("HmacSHA256 is not available.", exception);
        }
    }

    public static final class InvalidDataException extends RuntimeException {
        public InvalidDataException(String message) {
            super(message);
        }
    }
}
