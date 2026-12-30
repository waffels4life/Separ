package com.separ.assignment;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/public/assignments")
public class PublicAssignmentController {

    private final AssignmentService assignmentService;

    public PublicAssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/{shareToken}")
    public PublicAssignmentResponse getByShareToken(@PathVariable String shareToken) {
        Assignment assignment = assignmentService.findPublicAssignment(shareToken);
        return new PublicAssignmentResponse(
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getDeadline(),
                assignment.getMaxScore()
        );
    }

    public record PublicAssignmentResponse(
            String title,
            String description,
            Instant deadline,
            BigDecimal maxScore
    ) {
    }
}
