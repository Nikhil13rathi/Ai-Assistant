package com.nikhil.enterpriseai.guardrails;
import org.springframework.stereotype.Service;
@Service
public class RequestValidationService {
  public void validate(String question) {
    if (question == null || question.isBlank()) throw new IllegalArgumentException("Please enter a question.");
    if (question.length() > 4000) throw new IllegalArgumentException("Question must be 4,000 characters or fewer.");
  }
}
