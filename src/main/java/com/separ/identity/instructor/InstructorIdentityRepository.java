package com.separ.identity.instructor;

import com.separ.identity.authentication.IdentityProvider;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InstructorIdentityRepository
        extends JpaRepository<InstructorIdentity, InstructorIdentityId> {

    @EntityGraph(attributePaths = "instructor")
    Optional<InstructorIdentity> findByIdProviderAndExternalUserId(
            IdentityProvider provider,
            String externalUserId
    );
}
