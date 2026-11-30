package com.nikhil.enterpriseai.classification;
public record IntentClassification(RequestCategory category, double confidence, String reason, String requiredInformation) {}
