package com.separ.integration.eitaa;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EitaaDataVerifierTest {

    private static final long AUTH_DATE = 1798452072L;
    private static final String VALID_DATA = "user=%7B%22id%22%3A42%7D&auth_date=" + AUTH_DATE
            + "&hash=8d371dee10baa79f1532d9e77e7b2767a4854498577284e4bbec1d6398b7254b";

    private EitaaDataVerifier verifierAt(long epochSecond) {
        Clock clock = Clock.fixed(Instant.ofEpochSecond(epochSecond), ZoneOffset.UTC);
        return new EitaaDataVerifier("test-token", Duration.ofMinutes(5), clock);
    }

    @Test
    void acceptsValidSignedData() {
        assertEquals(
                "{\"id\":42}",
                verifierAt(AUTH_DATE + 10).verify(VALID_DATA).get("user")
        );
    }

    @Test
    void rejectsTamperedData() {
        assertThrows(
                EitaaDataVerifier.InvalidDataException.class,
                () -> verifierAt(AUTH_DATE + 10).verify(VALID_DATA.replace("%3A42", "%3A43"))
        );
    }

    @Test
    void rejectsExpiredData() {
        assertThrows(
                EitaaDataVerifier.InvalidDataException.class,
                () -> verifierAt(AUTH_DATE + 301).verify(VALID_DATA)
        );
    }

    @Test
    void rejectsDataTooFarInTheFuture() {
        assertThrows(
                EitaaDataVerifier.InvalidDataException.class,
                () -> verifierAt(AUTH_DATE - 62).verify(VALID_DATA)
        );
    }

    @Test
    void rejectsDuplicateFields() {
        assertThrows(
                EitaaDataVerifier.InvalidDataException.class,
                () -> verifierAt(AUTH_DATE + 10).verify(VALID_DATA + "&auth_date=" + AUTH_DATE)
        );
    }

    @Test
    void rejectsMissingHash() {
        assertThrows(
                EitaaDataVerifier.InvalidDataException.class,
                () -> verifierAt(AUTH_DATE + 10).verify("auth_date=" + AUTH_DATE)
        );
    }
}
