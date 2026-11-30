package com.nikhil.enterpriseai.approval;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name="leave_requests",
    uniqueConstraints=@UniqueConstraint(name="uk_leave_employee_idempotency",
        columnNames={"employee_subject","idempotency_key"}))
public class LeaveRequest {
    @Id private String id = UUID.randomUUID().toString();
    @Column(name="employee_subject",nullable=false) private String employeeSubject;
    @Column(name="start_date",nullable=false) private LocalDate startDate;
    @Column(name="end_date",nullable=false) private LocalDate endDate;
    @Column(nullable=false,length=1000) private String reason;
    @Column(nullable=false) private String status = "PENDING";
    @Column(name="idempotency_key",length=100) private String idempotencyKey;
    private String decidedBy;
    private String decisionComment;
    @Column(nullable=false) private Instant createdAt = Instant.now();
    private Instant decidedAt;

    protected LeaveRequest() {}
    public LeaveRequest(String subject, LocalDate start, LocalDate end, String reason, String idempotencyKey) {
        this.employeeSubject=subject; this.startDate=start; this.endDate=end;
        this.reason=reason; this.idempotencyKey=idempotencyKey;
    }
    public String getId(){return id;} public String getEmployeeSubject(){return employeeSubject;}
    public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;}
    public String getReason(){return reason;} public String getStatus(){return status;}
    public String getIdempotencyKey(){return idempotencyKey;} public String getDecidedBy(){return decidedBy;}
    public String getDecisionComment(){return decisionComment;}
    public Instant getCreatedAt(){return createdAt;} public Instant getDecidedAt(){return decidedAt;}
    public void decide(String actor, String newStatus, String comment) {
        if (!"PENDING".equals(status)) throw new IllegalStateException("Only pending requests can be decided.");
        if (!"APPROVED".equals(newStatus) && !"REJECTED".equals(newStatus))
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED.");
        status=newStatus; decidedBy=actor; decisionComment=comment; decidedAt=Instant.now();
    }
}
