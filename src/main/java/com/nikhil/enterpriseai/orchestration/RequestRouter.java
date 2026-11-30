package com.nikhil.enterpriseai.orchestration;

import com.nikhil.enterpriseai.classification.IntentClassification;
import com.nikhil.enterpriseai.classification.RequestCategory;
import org.springframework.stereotype.Component;

@Component
public class RequestRouter {
  private static final double MIN_CONFIDENCE = 0.75;

  public RequestCategory route(IntentClassification result) {
    if (result == null || result.category() == null) return RequestCategory.AMBIGUOUS;
    double confidence = result.confidence();
    if (!Double.isFinite(confidence) || confidence < 0 || confidence > 1
        || confidence < MIN_CONFIDENCE) return RequestCategory.AMBIGUOUS;
    return result.category();
  }
}
