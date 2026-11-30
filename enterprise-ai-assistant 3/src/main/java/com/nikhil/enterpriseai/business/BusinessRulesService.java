package com.nikhil.enterpriseai.business;

import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class BusinessRulesService {
    private final LeavePolicy policy;
    public BusinessRulesService(LeavePolicy policy) { this.policy = policy; }

    public void validateLeave(LocalDate start, LocalDate end, String reason) {
        if (start == null || end == null || reason == null || reason.isBlank())
            throw new BusinessRuleViolationException("Start date, end date and reason are required.");
        if (end.isBefore(start))
            throw new BusinessRuleViolationException("End date cannot be before start date.");
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        if (days > policy.getMaxConsecutiveDays())
            throw new BusinessRuleViolationException("Leave cannot exceed " + policy.getMaxConsecutiveDays() + " consecutive days.");
        if (start.isBefore(LocalDate.now().plusDays(policy.getAdvanceNoticeDays())))
            throw new BusinessRuleViolationException("Leave must be requested at least " + policy.getAdvanceNoticeDays() + " days in advance.");
    }
}
