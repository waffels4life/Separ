package com.separ.identity.authentication;

import com.separ.identity.instructor.Instructor;
import com.separ.identity.instructor.InstructorRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InstructorSessionService {

    private static final String INSTRUCTOR_ID = "separ.instructorId";

    private final InstructorRepository instructorRepository;

    public InstructorSessionService(InstructorRepository instructorRepository) {
        this.instructorRepository = instructorRepository;
    }

    public void start(HttpServletRequest request, Instructor instructor) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(INSTRUCTOR_ID, instructor.getId());
    }

    public Instructor requireCurrent(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        Object instructorId = session.getAttribute(INSTRUCTOR_ID);
        if (!(instructorId instanceof Long id)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return instructorRepository.findById(id)
                .orElseThrow(() -> {
                    session.invalidate();
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
                });
    }

    public void end(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
