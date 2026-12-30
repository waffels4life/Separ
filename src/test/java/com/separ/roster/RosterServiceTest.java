package com.separ.roster;

import com.separ.assignment.Assignment;
import com.separ.assignment.AssignmentRepository;
import com.separ.identity.instructor.Instructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RosterServiceTest {

    private AssignmentRepository assignmentRepository;
    private RosterEntryRepository rosterEntryRepository;
    private RosterExcelParser excelParser;
    private RosterService rosterService;
    private Instructor instructor;
    private Assignment assignment;
    private MultipartFile file;

    @BeforeEach
    void setUp() {
        assignmentRepository = mock(AssignmentRepository.class);
        rosterEntryRepository = mock(RosterEntryRepository.class);
        excelParser = mock(RosterExcelParser.class);
        rosterService = new RosterService(
                assignmentRepository,
                rosterEntryRepository,
                excelParser
        );

        instructor = mock(Instructor.class);
        when(instructor.getId()).thenReturn(7L);
        assignment = mock(Assignment.class);
        when(assignment.getId()).thenReturn(11L);
        file = mock(MultipartFile.class);

        when(excelParser.parse(file)).thenReturn(List.of(
                new RosterExcelParser.ParsedStudent(
                        "Student",
                        "123",
                        "989121234567"
                )
        ));
        when(assignmentRepository.findForRosterUpdate(11L, 7L))
                .thenReturn(Optional.of(assignment));
        when(rosterEntryRepository.hasLinkedStudents(11L)).thenReturn(false);
    }

    @Test
    void replacesRosterWhenNoStudentIsLinked() {
        int imported = rosterService.replaceRoster(11L, instructor, file);

        assertEquals(1, imported);
        verify(rosterEntryRepository).deleteAllByAssignmentId(11L);
        verify(rosterEntryRepository).saveAll(anyList());
    }

    @Test
    void refusesReplacementAfterFirstStudentIsLinked() {
        when(rosterEntryRepository.hasLinkedStudents(11L)).thenReturn(true);

        assertThrows(
                ResponseStatusException.class,
                () -> rosterService.replaceRoster(11L, instructor, file)
        );

        verify(rosterEntryRepository, never()).deleteAllByAssignmentId(11L);
        verify(rosterEntryRepository, never()).saveAll(anyList());
    }

    @Test
    void doesNotTouchDatabaseWhenParsingFails() {
        when(excelParser.parse(file)).thenThrow(
                new RosterFileException("Invalid workbook.")
        );

        assertThrows(
                RosterFileException.class,
                () -> rosterService.replaceRoster(11L, instructor, file)
        );

        verify(assignmentRepository, never()).findForRosterUpdate(11L, 7L);
        verify(rosterEntryRepository, never()).deleteAllByAssignmentId(11L);
        verify(rosterEntryRepository, never()).saveAll(anyList());
    }

    @Test
    void rejectsAssignmentsThatDoNotBelongToInstructor() {
        when(assignmentRepository.findForRosterUpdate(11L, 7L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> rosterService.replaceRoster(11L, instructor, file)
        );

        verify(rosterEntryRepository, never()).deleteAllByAssignmentId(11L);
    }
}
