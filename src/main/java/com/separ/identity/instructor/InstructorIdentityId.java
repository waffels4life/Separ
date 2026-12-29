package com.separ.identity.instructor;

import com.separ.identity.authentication.IdentityProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class InstructorIdentityId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "instructor_id", nullable = false)
    private Long instructorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 30)
    private IdentityProvider provider;

    protected InstructorIdentityId() {
    }

    public InstructorIdentityId(Long instructorId, IdentityProvider provider) {
        this.instructorId = Objects.requireNonNull(instructorId, "instructorId must not be null.");
        this.provider = Objects.requireNonNull(provider, "provider must not be null.");
    }

    public Long getInstructorId() {
        return instructorId;
    }

    public IdentityProvider getProvider() {
        return provider;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof InstructorIdentityId that)) return false;

        return Objects.equals(instructorId, that.instructorId)
                && provider == that.provider;
    }

    @Override
    public int hashCode() {
        return Objects.hash(instructorId, provider);
    }
}
