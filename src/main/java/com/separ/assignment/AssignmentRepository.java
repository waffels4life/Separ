package com.separ.assignment;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findAllByInstructor_IdOrderByCreatedAtDesc(Long instructorId);

    Optional<Assignment> findByIdAndInstructor_Id(Long id, Long instructorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select assignment
            from Assignment assignment
            where assignment.id = :assignmentId
              and assignment.instructor.id = :instructorId
            """)
    Optional<Assignment> findForRosterUpdate(
            @Param("assignmentId") Long assignmentId,
            @Param("instructorId") Long instructorId
    );

    Optional<Assignment> findByShareTokenAndActiveTrue(String shareToken);
}
