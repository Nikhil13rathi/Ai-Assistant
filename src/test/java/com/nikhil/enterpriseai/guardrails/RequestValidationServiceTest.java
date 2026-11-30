package com.nikhil.enterpriseai.guardrails;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RequestValidationServiceTest {
  private final RequestValidationService validator=new RequestValidationService();
  @Test void rejectsNull(){assertThrows(IllegalArgumentException.class,()->validator.validate(null));}
  @Test void rejectsBlank(){assertThrows(IllegalArgumentException.class,()->validator.validate("  "));}
  @Test void acceptsQuestion(){assertDoesNotThrow(()->validator.validate("What is leave policy?"));}
  @Test void rejectsTooLong(){assertThrows(IllegalArgumentException.class,()->validator.validate("x".repeat(4001)));}
}
