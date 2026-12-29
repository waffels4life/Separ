package com.separ.assignment;

import com.separ.identity.instructor.Instructor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "assignments")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    @NotBlank
    @Size(max = 200)
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description")
    private String description;

    @NotBlank
    @Size(max = 64)
    @Column(name = "share_token", nullable = false, unique = true, length = 64)
    private String shareToken;

    @NotNull
    @Column(name = "deadline", nullable = false)
    private Instant deadline;

    @NotNull
    @DecimalMin(value = "0.01")
    @DecimalMax(value = "999.99")
    @Column(name = "max_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxScore;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Generated(event = EventType.INSERT)
    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private Instant createdAt;

    protected Assignment() {
    }

    public Assignment(
            Instructor instructor,
            String title,
            String description,
            String shareToken,
            Instant deadline,
            BigDecimal maxScore
    ) {
        if (instructor == null || instructor.getId() == null) {
            throw new IllegalArgumentException("A persisted instructor is required.");
        }

        this.instructor = instructor;
        this.title = validateTitle(title);
        this.description = description;
        this.shareToken = validateShareToken(shareToken);
        this.deadline = validateDeadline(deadline);
        this.maxScore = validateMaxScore(maxScore);
    }

    public Long getId() {
        return id;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getShareToken() {
        return shareToken;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public BigDecimal getMaxScore() {
        return maxScore;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void updateDetails(
            String title,
            String description,
            Instant deadline,
            BigDecimal maxScore
    ) {
        this.title = validateTitle(title);
        this.description = description;
        this.deadline = validateDeadline(deadline);
        this.maxScore = validateMaxScore(maxScore);
    }

    public void deactivate() {
        this.active = false;
    }

    public void reactivate() {
        this.active = true;
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Assignment title must not be blank.");
        }
        if (title.length() > 200) {
            throw new IllegalArgumentException("Assignment title must not exceed 200 characters.");
        }
        return title;
    }

    private static String validateShareToken(String shareToken) {
        if (shareToken == null || shareToken.isBlank()) {
            throw new IllegalArgumentException("Share token must not be blank.");
        }
        if (shareToken.length() > 64) {
            throw new IllegalArgumentException("Share token must not exceed 64 characters.");
        }
        return shareToken;
    }

    private static Instant validateDeadline(Instant deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Assignment deadline must not be null.");
        }
        return deadline;
    }

    private static BigDecimal validateMaxScore(BigDecimal maxScore) {
        if (maxScore == null || maxScore.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Maximum score must be greater than zero.");
        }
        if (maxScore.compareTo(new BigDecimal("999.99")) > 0
                || maxScore.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Maximum score must fit NUMERIC(5,2).");
        }
        return maxScore;
    }
}
