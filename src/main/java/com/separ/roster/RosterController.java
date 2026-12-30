package com.separ.roster;

import com.separ.identity.authentication.InstructorSessionService;
import com.separ.identity.instructor.Instructor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/assignments")
public class RosterController {

    private final RosterService rosterService;
    private final InstructorSessionService sessionService;

    public RosterController(
            RosterService rosterService,
            InstructorSessionService sessionService
    ) {
        this.rosterService = rosterService;
        this.sessionService = sessionService;
    }

    @PutMapping("/{assignmentId}/roster")
    public ResponseEntity<RosterImportResponse> replaceRoster(
            @PathVariable Long assignmentId,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request
    ) {
        Instructor instructor = sessionService.requireCurrent(request);
        int imported = rosterService.replaceRoster(assignmentId, instructor, file);

        return ResponseEntity.status(HttpStatus.OK)
                .body(new RosterImportResponse(assignmentId, imported));
    }

    public record RosterImportResponse(Long assignmentId, int imported) {
    }
}
