package com.separ.identity.instructor;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class InstructorIdentityId implements Serializable {

    @Column(name = "instructor_id")
    private Long instructorId;

    @Column(name = "provider", length = 30)
    private String provider;

    protected InstructorIdentityId() {
    }

    public InstructorIdentityId(Long instructorId, String provider) {
        this.instructorId = instructorId;
        this.provider = provider;
    }

    public Long getInstructorId() {
        return instructorId;
    }

    public String getProvider() {
        return provider;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof InstructorIdentityId that)) return false;

        return Objects.equals(instructorId, that.instructorId)
                && Objects.equals(provider, that.provider);
    }

    @Override
    public int hashCode() {
        return Objects.hash(instructorId, provider);
    }
}
