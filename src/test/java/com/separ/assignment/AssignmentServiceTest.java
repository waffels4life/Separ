package com.separ.assignment;

import com.separ.identity.instructor.Instructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AssignmentServiceTest {

    private AssignmentRepository assignmentRepository;
    private AssignmentService assignmentService;
    private Instructor instructor;

    @BeforeEach
    void setUp() {
        assignmentRepository = mock(AssignmentRepository.class);
        assignmentService = new AssignmentService(assignmentRepository);
        instructor = mock(Instructor.class);
        when(instructor.getId()).thenReturn(1L);
        when(assignmentRepository.save(any(Assignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createsAssignmentWithSecureShareToken() {
        Instant deadline = Instant.now().plusSeconds(3600);

        Assignment assignment = assignmentService.create(
                instructor,
                "Operating Systems",
                "Chapter one",
                deadline,
                new BigDecimal("20.00")
        );

        assertNotNull(assignment);
        assertEquals("Operating Systems", assignment.getTitle());
        assertEquals(deadline, assignment.getDeadline());
        assertEquals(new BigDecimal("20.00"), assignment.getMaxScore());
        assertEquals(43, assignment.getShareToken().length());
        assertTrue(assignment.getShareToken().matches("[A-Za-z0-9_-]+"));
    }

    @Test
    void rejectsDeadlineThatIsNotInFuture() {
        assertThrows(
                ResponseStatusException.class,
                () -> assignmentService.create(
                        instructor,
                        "Operating Systems",
                        null,
                        Instant.now().minusSeconds(1),
                        new BigDecimal("20")
                )
        );
    }

    @Test
    void rejectsMaximumScoreOutsideDatabasePrecision() {
        assertThrows(
                ResponseStatusException.class,
                () -> assignmentService.create(
                        instructor,
                        "Operating Systems",
                        null,
                        Instant.now().plusSeconds(3600),
                        new BigDecimal("1000")
                )
        );
    }

    @Test
    void rejectsMaximumScoreWithMoreThanTwoDecimalPlaces() {
        assertThrows(
                ResponseStatusException.class,
                () -> assignmentService.create(
                        instructor,
                        "Operating Systems",
                        null,
                        Instant.now().plusSeconds(3600),
                        new BigDecimal("10.123")
                )
        );
    }
}
