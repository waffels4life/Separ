package com.separ.identity.instructor;

import com.separ.identity.authentication.IdentityProvider;
import com.separ.integration.eitaa.VerifiedEitaaUser;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class InstructorRegistrationService {

    private final InstructorRepository instructorRepository;
    private final InstructorIdentityRepository identityRepository;
    private final TransactionTemplate transactionTemplate;

    public InstructorRegistrationService(
            InstructorRepository instructorRepository,
            InstructorIdentityRepository identityRepository,
            PlatformTransactionManager transactionManager
    ) {
        this.instructorRepository = instructorRepository;
        this.identityRepository = identityRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public Instructor registerOrFind(VerifiedEitaaUser verifiedUser) {
        if (verifiedUser == null) {
            throw new IllegalArgumentException("A verified Eitaa user is required.");
        }

        try {
            return transactionTemplate.execute(status -> registerOrFindInTransaction(verifiedUser));
        } catch (DataIntegrityViolationException exception) {
            return identityRepository
                    .findByIdProviderAndExternalUserId(
                            IdentityProvider.EITAA,
                            verifiedUser.getExternalUserId()
                    )
                    .map(InstructorIdentity::getInstructor)
                    .orElseThrow(() -> exception);
        }
    }

    private Instructor registerOrFindInTransaction(VerifiedEitaaUser verifiedUser) {
        return identityRepository
                .findByIdProviderAndExternalUserId(
                        IdentityProvider.EITAA,
                        verifiedUser.getExternalUserId()
                )
                .map(InstructorIdentity::getInstructor)
                .orElseGet(() -> createInstructor(verifiedUser));
    }

    private Instructor createInstructor(VerifiedEitaaUser verifiedUser) {
        String initialName = verifiedUser.getDisplayName();
        if (initialName == null || initialName.isBlank()) {
            initialName = "Eitaa user";
        }
        if (initialName.length() > 150) {
            initialName = initialName.substring(0, 150);
        }

        Instructor instructor = instructorRepository.saveAndFlush(new Instructor(initialName));
        identityRepository.saveAndFlush(
                new InstructorIdentity(
                        instructor,
                        IdentityProvider.EITAA,
                        verifiedUser.getExternalUserId()
                )
        );
        return instructor;
    }
}
