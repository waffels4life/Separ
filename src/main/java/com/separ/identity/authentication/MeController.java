package com.separ.identity.authentication;

import com.separ.identity.instructor.Instructor;
import com.separ.identity.instructor.InstructorRepository;
import com.separ.integration.eitaa.EitaaAuthenticator;
import com.separ.integration.eitaa.EitaaDataVerifier;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class MeController {

    private static final String INSTRUCTOR_ID = "separ.instructorId";

    private final EitaaAuthenticator eitaaAuthenticator;
    private final InstructorRepository instructorRepository;

    public MeController(
            EitaaAuthenticator eitaaAuthenticator,
            InstructorRepository instructorRepository
    ) {
        this.eitaaAuthenticator = eitaaAuthenticator;
        this.instructorRepository = instructorRepository;
    }

    @PostMapping("/auth/eitaa")
    public MeResponse authenticate(
            @Valid @RequestBody EitaaLoginRequest loginRequest,
            HttpServletRequest request
    ) {
        Instructor instructor = eitaaAuthenticator.authenticate(loginRequest.initData());

        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(INSTRUCTOR_ID, instructor.getId());

        return MeResponse.from(instructor);
    }

    @GetMapping("/me")
    public MeResponse me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        Object instructorId = session.getAttribute(INSTRUCTOR_ID);
        if (!(instructorId instanceof Long id)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return instructorRepository.findById(id)
                .map(MeResponse::from)
                .orElseThrow(() -> {
                    session.invalidate();
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
                });
    }

    @DeleteMapping("/auth/session")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(EitaaDataVerifier.InvalidDataException.class)
    public ResponseEntity<ErrorResponse> handleInvalidEitaaData() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("Eitaa authentication data is invalid or expired."));
    }

    public record EitaaLoginRequest(
            @NotBlank
            @Size(max = 8192)
            String initData
    ) {
    }

    public record MeResponse(Long id, String fullName) {
        private static MeResponse from(Instructor instructor) {
            return new MeResponse(instructor.getId(), instructor.getFullName());
        }
    }

    public record ErrorResponse(String message) {
    }
}
