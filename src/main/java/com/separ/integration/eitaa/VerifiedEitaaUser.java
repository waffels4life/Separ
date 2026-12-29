package com.separ.integration.eitaa;

/**
 * Represents an Eitaa identity whose payload has already been verified
 * by the Eitaa integration layer.
 *
 * The package-private constructor prevents controllers in other packages
 * from creating this value directly from untrusted request data.
 */
public final class VerifiedEitaaUser {

    private final String externalUserId;
    private final String displayName;

    VerifiedEitaaUser(String externalUserId, String displayName) {
        if (externalUserId == null || externalUserId.isBlank()) {
            throw new IllegalArgumentException("Verified Eitaa user ID must not be blank.");
        }
        if (externalUserId.length() > 100) {
            throw new IllegalArgumentException("Verified Eitaa user ID must not exceed 100 characters.");
        }

        this.externalUserId = externalUserId;
        this.displayName = displayName;
    }

    public String getExternalUserId() {
        return externalUserId;
    }

    public String getDisplayName() {
        return displayName;
    }
}
