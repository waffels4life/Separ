package com.separ.roster;

import com.separ.assignment.Assignment;
import com.separ.assignment.AssignmentRepository;
import com.separ.identity.instructor.Instructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RosterService {

    private final AssignmentRepository assignmentRepository;
    private final RosterEntryRepository rosterEntryRepository;
    private final RosterExcelParser excelParser;

    public RosterService(
            AssignmentRepository assignmentRepository,
            RosterEntryRepository rosterEntryRepository,
            RosterExcelParser excelParser
    ) {
        this.assignmentRepository = assignmentRepository;
        this.rosterEntryRepository = rosterEntryRepository;
        this.excelParser = excelParser;
    }

    @Transactional
    public int replaceRoster(Long assignmentId, Instructor instructor, MultipartFile file) {
        if (instructor == null || instructor.getId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        List<RosterExcelParser.ParsedStudent> students = excelParser.parse(file);

        Assignment assignment = assignmentRepository
                .findForRosterUpdate(assignmentId, instructor.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (rosterEntryRepository.hasLinkedStudents(assignmentId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The roster cannot be replaced after a student has been linked."
            );
        }

        rosterEntryRepository.deleteAllByAssignmentId(assignmentId);

        List<RosterEntry> entries = students.stream()
                .map(student -> new RosterEntry(
                        assignment,
                        student.name(),
                        student.studentNumber(),
                        student.phoneNumber()
                ))
                .toList();

        rosterEntryRepository.saveAll(entries);
        return entries.size();
    }
}
