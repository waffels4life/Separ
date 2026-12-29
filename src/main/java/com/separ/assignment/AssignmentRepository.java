package com.separ.assignment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findAllByInstructor_IdOrderByCreatedAtDesc(Long instructorId);

    Optional<Assignment> findByIdAndInstructor_Id(Long id, Long instructorId);

    Optional<Assignment> findByShareTokenAndActiveTrue(String shareToken);
}
