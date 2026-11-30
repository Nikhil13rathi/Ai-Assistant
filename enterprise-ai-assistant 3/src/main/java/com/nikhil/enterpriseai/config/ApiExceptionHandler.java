package com.nikhil.enterpriseai.config;

import com.nikhil.enterpriseai.business.BusinessRuleViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(MethodArgumentNotValidException.class)
  ProblemDetail validation(MethodArgumentNotValidException ex) {
    ProblemDetail p=ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    p.setTitle("Validation failed");
    p.setDetail(ex.getBindingResult().getFieldErrors().stream()
        .map(e->e.getField()+": "+e.getDefaultMessage()).findFirst().orElse("Invalid request"));
    return p;
  }
  @ExceptionHandler(BusinessRuleViolationException.class)
  ProblemDetail businessRule(BusinessRuleViolationException ex) {
    ProblemDetail p=ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
    p.setTitle("Business rule violation"); p.setDetail(ex.getMessage()); return p;
  }
  @ExceptionHandler(AccessDeniedException.class)
  ProblemDetail forbidden(AccessDeniedException ex) {
    ProblemDetail p=ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
    p.setTitle("Access denied"); p.setDetail("You are not authorized to perform this operation."); return p;
  }
  @ExceptionHandler(IllegalArgumentException.class)
  ProblemDetail badRequest(IllegalArgumentException ex) {
    ProblemDetail p=ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    p.setTitle("Invalid request"); p.setDetail(ex.getMessage()); return p;
  }
  @ExceptionHandler(Exception.class)
  ProblemDetail unexpected(Exception ex) {
    ProblemDetail p=ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    p.setTitle("Request could not be processed");
    p.setDetail("An unexpected error occurred. Please try again later."); return p;
  }
}
