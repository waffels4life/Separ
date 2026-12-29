package com.separ.identity.authentication;

import com.separ.identity.instructor.Instructor;
import com.separ.integration.eitaa.EitaaAuthenticator;
import com.separ.integration.eitaa.EitaaDataVerifier;
import jakarta.servlet.http.HttpServletRequest;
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

@RestController
@RequestMapping("/api")
public class MeController {

    private final EitaaAuthenticator eitaaAuthenticator;
    private final InstructorSessionService sessionService;

    public MeController(
            EitaaAuthenticator eitaaAuthenticator,
            InstructorSessionService sessionService
    ) {
        this.eitaaAuthenticator = eitaaAuthenticator;
        this.sessionService = sessionService;
    }

    @PostMapping("/auth/eitaa")
    public MeResponse authenticate(
            @Valid @RequestBody EitaaLoginRequest loginRequest,
            HttpServletRequest request
    ) {
        Instructor instructor = eitaaAuthenticator.authenticate(loginRequest.initData());
        sessionService.start(request, instructor);
        return MeResponse.from(instructor);
    }

    @GetMapping("/me")
    public MeResponse me(HttpServletRequest request) {
        return MeResponse.from(sessionService.requireCurrent(request));
    }

    @DeleteMapping("/auth/session")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        sessionService.end(request);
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
