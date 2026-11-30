package com.nikhil.enterpriseai.business;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

class BusinessRulesServiceTest {
    @Test
    void rejectsLeaveLongerThanConfiguredMaximum() {
        LeavePolicy policy = new LeavePolicy();
        policy.setMaxConsecutiveDays(30);
        policy.setAdvanceNoticeDays(0);
        BusinessRulesService service = new BusinessRulesService(policy);
        LocalDate start = LocalDate.now().plusDays(5);
        assertThrows(BusinessRuleViolationException.class,
            () -> service.validateLeave(start, start.plusDays(30), "Annual leave"));
    }

    @Test
    void acceptsLeaveWithinConfiguredMaximumAndNoticePeriod() {
        LeavePolicy policy = new LeavePolicy();
        policy.setMaxConsecutiveDays(30);
        policy.setAdvanceNoticeDays(2);
        BusinessRulesService service = new BusinessRulesService(policy);
        LocalDate start = LocalDate.now().plusDays(5);
        assertDoesNotThrow(() -> service.validateLeave(start, start.plusDays(4), "Annual leave"));
    }

    @Test
    void rejectsEndDateBeforeStartDate() {
        BusinessRulesService service = new BusinessRulesService(new LeavePolicy());
        assertThrows(BusinessRuleViolationException.class,
            () -> service.validateLeave(LocalDate.now().plusDays(5), LocalDate.now().plusDays(3), "Annual leave"));
    }
}
