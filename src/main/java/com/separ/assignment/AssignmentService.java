package com.separ.assignment;

import com.separ.identity.instructor.Instructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
@Transactional
public class AssignmentService {

    private static final BigDecimal MAX_SCORE_LIMIT = new BigDecimal("999.99");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AssignmentRepository assignmentRepository;

    public AssignmentService(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

    public Assignment create(
            Instructor instructor,
            String title,
            String description,
            Instant deadline,
            BigDecimal maxScore
    ) {
        if (instructor == null || instructor.getId() == null) {
            throw new IllegalArgumentException("A persisted instructor is required.");
        }
        if (deadline == null || !deadline.isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Assignment deadline must be in the future."
            );
        }
        validateMaxScore(maxScore);

        Assignment assignment = new Assignment(
                instructor,
                title,
                description,
                generateShareToken(),
                deadline,
                maxScore
        );

        return assignmentRepository.save(assignment);
    }

    @Transactional(readOnly = true)
    public Assignment findPublicAssignment(String shareToken) {
        return assignmentRepository.findByShareTokenAndActiveTrue(shareToken)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Assignment was not found."
                ));
    }

    private static void validateMaxScore(BigDecimal maxScore) {
        if (maxScore == null
                || maxScore.compareTo(BigDecimal.ZERO) <= 0
                || maxScore.compareTo(MAX_SCORE_LIMIT) > 0
                || maxScore.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum score must be between 0.01 and 999.99 with at most two decimal places."
            );
        }
    }

    private static String generateShareToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
