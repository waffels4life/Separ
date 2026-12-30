package com.separ.roster;

import com.separ.assignment.Assignment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;

@Entity
@Table(name = "roster_entries")
public class RosterEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @Column(name = "student_name", nullable = false, length = 150)
    private String studentName;

    @Column(name = "student_number", nullable = false, length = 50)
    private String studentNumber;

    @Column(name = "phone_number", nullable = false, length = 12)
    private String phoneNumber;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    protected RosterEntry() {
    }

    public RosterEntry(
            Assignment assignment,
            String studentName,
            String studentNumber,
            String phoneNumber
    ) {
        if (assignment == null || assignment.getId() == null) {
            throw new IllegalArgumentException("A persisted assignment is required.");
        }
        this.assignment = assignment;
        this.studentName = requireText(studentName, "Student name");
        this.studentNumber = requireText(studentNumber, "Student number");
        this.phoneNumber = requireText(phoneNumber, "Phone number");
    }

    public Long getId() {
        return id;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return value;
    }
}
