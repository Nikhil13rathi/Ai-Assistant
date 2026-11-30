package com.nikhil.enterpriseai.business;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.leave-policy")
public class LeavePolicy {
    private int maxConsecutiveDays = 30;
    private int advanceNoticeDays = 2;
    public int getMaxConsecutiveDays() { return maxConsecutiveDays; }
    public void setMaxConsecutiveDays(int v) { this.maxConsecutiveDays = v; }
    public int getAdvanceNoticeDays() { return advanceNoticeDays; }
    public void setAdvanceNoticeDays(int v) { this.advanceNoticeDays = v; }
}
