package com.separ.identity.authentication;

import com.separ.identity.instructor.Instructor;
import com.separ.identity.instructor.InstructorRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("dev")
public class DevelopmentAuthController {

    private final InstructorRepository instructorRepository;
    private final InstructorSessionService sessionService;

    public DevelopmentAuthController(
            InstructorRepository instructorRepository,
            InstructorSessionService sessionService
    ) {
        this.instructorRepository = instructorRepository;
        this.sessionService = sessionService;
    }

    @PostMapping("/api/dev/auth")
    public MeController.MeResponse authenticate(HttpServletRequest request) {
        Instructor instructor = instructorRepository.saveAndFlush(
                new Instructor("مدرس آزمایشی سپار")
        );
        sessionService.start(request, instructor);
        return new MeController.MeResponse(instructor.getId(), instructor.getFullName());
    }
}
