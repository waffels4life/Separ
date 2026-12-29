package com.separ.integration.eitaa;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.separ.identity.instructor.Instructor;
import com.separ.identity.instructor.InstructorRegistrationService;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EitaaAuthenticator {

    private final EitaaDataVerifier dataVerifier;
    private final ObjectMapper objectMapper;
    private final InstructorRegistrationService registrationService;

    public EitaaAuthenticator(
            EitaaDataVerifier dataVerifier,
            ObjectMapper objectMapper,
            InstructorRegistrationService registrationService
    ) {
        this.dataVerifier = dataVerifier;
        this.objectMapper = objectMapper;
        this.registrationService = registrationService;
    }

    public Instructor authenticate(String rawInitData) {
        Map<String, String> verifiedFields = dataVerifier.verify(rawInitData);
        String userJson = verifiedFields.get("user");

        if (userJson == null || userJson.isBlank()) {
            throw new EitaaDataVerifier.InvalidDataException("Eitaa user data is missing.");
        }

        final JsonNode user;
        try {
            user = objectMapper.readTree(userJson);
        } catch (Exception exception) {
            throw new EitaaDataVerifier.InvalidDataException("Eitaa user data is malformed.");
        }

        JsonNode id = user.get("id");
        JsonNode firstName = user.get("first_name");

        if (id == null || !id.isIntegralNumber() || id.bigIntegerValue().signum() <= 0) {
            throw new EitaaDataVerifier.InvalidDataException("Eitaa user ID is invalid.");
        }
        if (firstName == null || !firstName.isString() || firstName.asString().isBlank()) {
            throw new EitaaDataVerifier.InvalidDataException("Eitaa user name is missing.");
        }

        String externalUserId = id.bigIntegerValue().toString();
        String displayName = firstName.asString().strip();

        JsonNode lastName = user.get("last_name");
        if (lastName != null && lastName.isString() && !lastName.asString().isBlank()) {
            displayName += " " + lastName.asString().strip();
        }

        return registrationService.registerOrFind(
                new VerifiedEitaaUser(externalUserId, displayName)
        );
    }
}
