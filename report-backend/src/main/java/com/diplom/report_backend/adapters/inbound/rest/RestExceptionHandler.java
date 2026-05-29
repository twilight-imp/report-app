package com.diplom.report_backend.adapters.inbound.rest;

import com.diplom.report_backend.application.exception.ApplicationException;
import com.diplom.report_backend.application.exception.NotFoundException;
import com.diplom.report_backend.application.exception.ValidationException;
import com.diplom.report_backend.domain.report.exception.ReportDomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        detail.setTitle("Not Found");
        detail.setType(URI.create("about:blank"));
        return detail;
    }

    @ExceptionHandler({ValidationException.class, ReportDomainException.class})
    public ProblemDetail badRequest(RuntimeException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        detail.setTitle("Bad Request");
        detail.setType(URI.create("about:blank"));
        return detail;
    }

    @ExceptionHandler(ApplicationException.class)
    public ProblemDetail application(ApplicationException exception) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
        detail.setTitle("Application Error");
        detail.setType(URI.create("about:blank"));
        return detail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException exception) {
        String msg = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, msg);
        detail.setTitle("Validation Error");
        detail.setType(URI.create("about:blank"));
        return detail;
    }
}
