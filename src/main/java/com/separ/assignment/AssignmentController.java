package com.separ.assignment;

import com.separ.identity.authentication.InstructorSessionService;
import com.separ.identity.instructor.Instructor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final InstructorSessionService sessionService;

    public AssignmentController(
            AssignmentService assignmentService,
            InstructorSessionService sessionService
    ) {
        this.assignmentService = assignmentService;
        this.sessionService = sessionService;
    }

    @PostMapping
    public ResponseEntity<AssignmentResponse> create(
            @Valid @RequestBody CreateAssignmentRequest request,
            HttpServletRequest servletRequest
    ) {
        Instructor instructor = sessionService.requireCurrent(servletRequest);

        Assignment assignment = assignmentService.create(
                instructor,
                request.title(),
                request.description(),
                request.deadline(),
                request.maxScore()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AssignmentResponse.from(assignment));
    }

    public record CreateAssignmentRequest(
            @NotBlank
            @Size(max = 200)
            String title,

            String description,

            @NotNull
            @Future
            Instant deadline,

            @NotNull
            @DecimalMin("0.01")
            @Digits(integer = 3, fraction = 2)
            BigDecimal maxScore
    ) {
    }

    public record AssignmentResponse(
            Long id,
            String title,
            String description,
            Instant deadline,
            BigDecimal maxScore,
            String shareToken,
            Instant createdAt
    ) {
        private static AssignmentResponse from(Assignment assignment) {
            return new AssignmentResponse(
                    assignment.getId(),
                    assignment.getTitle(),
                    assignment.getDescription(),
                    assignment.getDeadline(),
                    assignment.getMaxScore(),
                    assignment.getShareToken(),
                    assignment.getCreatedAt()
            );
        }
    }
}
