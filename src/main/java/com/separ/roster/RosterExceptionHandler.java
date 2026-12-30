package com.separ.roster;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.List;

@RestControllerAdvice
public class RosterExceptionHandler {

    @ExceptionHandler(RosterValidationException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(
            RosterValidationException exception
    ) {
        return ResponseEntity.unprocessableEntity()
                .body(new ValidationErrorResponse(exception.getErrors()));
    }

    @ExceptionHandler(RosterFileException.class)
    public ResponseEntity<FileErrorResponse> handleFile(RosterFileException exception) {
        return ResponseEntity.badRequest()
                .body(new FileErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<FileErrorResponse> handleTooLarge(
            MaxUploadSizeExceededException exception
    ) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(new FileErrorResponse("The file must not exceed 2 MB."));
    }

    public record ValidationErrorResponse(List<RosterExcelParser.RowError> errors) {
    }

    public record FileErrorResponse(String message) {
    }
}
