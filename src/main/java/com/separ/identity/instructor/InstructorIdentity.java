package com.separ.identity.instructor;

import com.separ.identity.authentication.IdentityProvider;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "instructor_identities")
public class InstructorIdentity {

    @EmbeddedId
    private InstructorIdentityId id;

    @MapsId("instructorId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    @Column(name = "external_user_id", nullable = false, length = 100)
    private String externalUserId;

    protected InstructorIdentity() {
    }

    public InstructorIdentity(
            Instructor instructor,
            IdentityProvider provider,
            String externalUserId
    ) {
        if (instructor == null || instructor.getId() == null) {
            throw new IllegalArgumentException("A persisted instructor is required.");
        }
        if (externalUserId == null || externalUserId.isBlank()) {
            throw new IllegalArgumentException("External user ID must not be blank.");
        }
        if (externalUserId.length() > 100) {
            throw new IllegalArgumentException("External user ID must not exceed 100 characters.");
        }

        this.instructor = instructor;
        this.id = new InstructorIdentityId(instructor.getId(), provider);
        this.externalUserId = externalUserId;
    }

    public InstructorIdentityId getId() {
        return id;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public String getExternalUserId() {
        return externalUserId;
    }
}
