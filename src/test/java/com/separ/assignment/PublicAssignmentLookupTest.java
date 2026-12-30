package com.separ.assignment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PublicAssignmentLookupTest {

    private AssignmentRepository assignmentRepository;
    private AssignmentService assignmentService;

    @BeforeEach
    void setUp() {
        assignmentRepository = mock(AssignmentRepository.class);
        assignmentService = new AssignmentService(assignmentRepository);
    }

    @Test
    void findsActiveAssignmentByShareToken() {
        Assignment assignment = mock(Assignment.class);
        when(assignmentRepository.findByShareTokenAndActiveTrue("valid-token"))
                .thenReturn(Optional.of(assignment));

        assertEquals(assignment, assignmentService.findPublicAssignment("valid-token"));
    }

    @Test
    void rejectsUnknownOrInactiveShareToken() {
        when(assignmentRepository.findByShareTokenAndActiveTrue("unknown"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> assignmentService.findPublicAssignment("unknown")
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}
