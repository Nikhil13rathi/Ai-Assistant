package com.nikhil.enterpriseai.orchestration;
import com.nikhil.enterpriseai.classification.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
class RequestRouterTest {
  private final RequestRouter router=new RequestRouter();
  @Test void routesPolicy(){assertEquals(RequestCategory.HR_POLICY,router.route(new IntentClassification(RequestCategory.HR_POLICY,.95,"policy","")));}
  @Test void lowConfidenceBecomesAmbiguous(){assertEquals(RequestCategory.AMBIGUOUS,router.route(new IntentClassification(RequestCategory.HR_OPERATION,.4,"unclear","")));}
  @Test void nullBecomesAmbiguous(){assertEquals(RequestCategory.AMBIGUOUS,router.route(null));}
  @Test void nanBecomesAmbiguous(){assertEquals(RequestCategory.AMBIGUOUS,router.route(new IntentClassification(RequestCategory.HR_OPERATION,Double.NaN,"invalid","")));}
  @Test void outOfRangeBecomesAmbiguous(){assertEquals(RequestCategory.AMBIGUOUS,router.route(new IntentClassification(RequestCategory.HR_OPERATION,1.5,"invalid","")));}
}
